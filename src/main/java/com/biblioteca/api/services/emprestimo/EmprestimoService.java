package com.biblioteca.api.services.emprestimo;

import com.biblioteca.api.dto.requests.EmprestimoRequest;
import com.biblioteca.api.dto.responses.EmprestimoResponse;
import com.biblioteca.api.exceptions.ResourceNotFoundException;
import com.biblioteca.api.models.emprestimo.EmprestimoModel;
import com.biblioteca.api.models.emprestimo.StatusEmprestimo;
import com.biblioteca.api.models.leitor.LeitorModel;
import com.biblioteca.api.models.livro.LivroModel;
import com.biblioteca.api.repositorys.emprestimo.EmprestimoRepository;
import com.biblioteca.api.repositorys.leitor.LeitorRepository;
import com.biblioteca.api.repositorys.livro.LivroRepository;
import com.biblioteca.api.services.emprestimo.strategy.PoliticaLeitorResolver;
import com.biblioteca.api.services.emprestimo.strategy.PoliticaLeitorStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class EmprestimoService {

    private static final long NENHUM_EXEMPLAR_DISPONIVEL = 0L;

    private final EmprestimoRepository emprestimoRepository;
    private final LeitorRepository leitorRepository;
    private final LivroRepository livroRepository;
    private final PoliticaLeitorResolver politicaLeitorResolver;
    private final Clock clock;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LeitorRepository leitorRepository,
            LivroRepository livroRepository,
            PoliticaLeitorResolver politicaLeitorResolver,
            Clock clock) {
        this.emprestimoRepository = emprestimoRepository;
        this.leitorRepository = leitorRepository;
        this.livroRepository = livroRepository;
        this.politicaLeitorResolver = politicaLeitorResolver;
        this.clock = clock;
    }

    public List<EmprestimoResponse> listar(Long leitorId, Boolean ativos) {
        return emprestimoRepository.findAll().stream()
                .filter(emprestimo -> correspondeAoLeitor(emprestimo, leitorId))
                .filter(emprestimo -> correspondeAoStatusAtivo(emprestimo, ativos))
                .map(this::toResponse)
                .toList();
    }

    public EmprestimoResponse buscarPorId(Long id) {
        EmprestimoModel emprestimo = buscarEmprestimoOuFalhar(id);
        return toResponse(emprestimo);
    }

    public EmprestimoResponse realizarEmprestimo(EmprestimoRequest request) {
        LeitorModel leitor = buscarLeitorOuFalhar(request.leitorId());
        LivroModel livro = buscarLivroOuFalhar(request.livroId());
        LocalDate hoje = LocalDate.now(clock);
        PoliticaLeitorStrategy politica = politicaLeitorResolver.resolver(leitor.getTipo());

        validarDisponibilidadeLivro(livro);
        validarLeitorSemAtraso(leitor, hoje);
        validarLimiteEmprestimosLeitor(leitor, politica);

        EmprestimoModel salvo = criarESalvarEmprestimo(leitor, livro, hoje, politica);
        return EmprestimoResponse.de(salvo, livro, leitor);
    }

    public EmprestimoResponse registrarDevolucao(Long id) {
        EmprestimoModel emprestimo = buscarEmprestimoOuFalhar(id);
        validarEmprestimoNaoDevolvido(emprestimo);

        LocalDate hoje = LocalDate.now(clock);
        LeitorModel leitor = buscarLeitorOuFalhar(emprestimo.getLeitorId());
        LivroModel livro = buscarLivroOuFalhar(emprestimo.getLivroId());

        BigDecimal multa = calcularMulta(emprestimo, leitor, hoje);
        EmprestimoModel salvo = finalizarDevolucao(emprestimo, hoje, multa);

        return EmprestimoResponse.de(salvo, livro, leitor);
    }

    public List<EmprestimoResponse> listarAtrasados() {
        LocalDate hoje = LocalDate.now(clock);
        return emprestimoRepository.findAll().stream()
                .filter(emprestimo -> estaAtrasado(emprestimo, hoje))
                .map(this::toResponse)
                .toList();
    }

    private boolean correspondeAoLeitor(EmprestimoModel emprestimo, Long leitorId) {
        return leitorId == null || leitorId.equals(emprestimo.getLeitorId());
    }

    private boolean correspondeAoStatusAtivo(EmprestimoModel emprestimo, Boolean ativos) {
        if (ativos == null) {
            return true;
        }
        StatusEmprestimo statusEsperado = ativos ? StatusEmprestimo.ATIVO : StatusEmprestimo.DEVOLVIDO;
        return statusEsperado.equals(emprestimo.getStatus());
    }

    private void validarDisponibilidadeLivro(LivroModel livro) {
        long emprestimosAtivosLivro = emprestimoRepository.contarAtivosPorLivroId(livro.getId());
        long disponiveis = livro.getQuantidadeTotal() - emprestimosAtivosLivro;
        if (disponiveis <= NENHUM_EXEMPLAR_DISPONIVEL) {
            throw new IllegalStateException("Não há exemplares disponíveis para o livro ID " + livro.getId() + ".");
        }
    }

    private void validarLeitorSemAtraso(LeitorModel leitor, LocalDate hoje) {
        boolean possuiAtraso = emprestimoRepository.findAll().stream()
                .anyMatch(emprestimo -> leitor.getId().equals(emprestimo.getLeitorId())
                        && estaAtrasado(emprestimo, hoje));
        if (possuiAtraso) {
            throw new IllegalStateException("Leitor possui empréstimo em atraso e não pode realizar novos empréstimos.");
        }
    }

    private void validarLimiteEmprestimosLeitor(LeitorModel leitor, PoliticaLeitorStrategy politica) {
        long ativosLeitor = emprestimoRepository.contarAtivosPorLeitorId(leitor.getId());
        if (ativosLeitor >= politica.limiteEmprestimosAtivos()) {
            throw new IllegalStateException(
                    "Leitor do tipo " + leitor.getTipo() + " atingiu o limite de " + politica.limiteEmprestimosAtivos() + " empréstimos ativos."
            );
        }
    }

    private EmprestimoModel criarESalvarEmprestimo(
            LeitorModel leitor,
            LivroModel livro,
            LocalDate hoje,
            PoliticaLeitorStrategy politica) {
        EmprestimoModel novoEmprestimo = new EmprestimoModel(
                null,
                leitor.getId(),
                livro.getId(),
                hoje,
                hoje.plusDays(politica.prazoEmDias()),
                null,
                BigDecimal.ZERO,
                StatusEmprestimo.ATIVO
        );
        return emprestimoRepository.save(novoEmprestimo);
    }

    private void validarEmprestimoNaoDevolvido(EmprestimoModel emprestimo) {
        if (StatusEmprestimo.DEVOLVIDO.equals(emprestimo.getStatus())) {
            throw new IllegalStateException("Empréstimo com ID " + emprestimo.getId() + " já foi devolvido.");
        }
    }

    private BigDecimal calcularMulta(EmprestimoModel emprestimo, LeitorModel leitor, LocalDate hoje) {
        if (!hoje.isAfter(emprestimo.getDataPrevistaDevolucao())) {
            return BigDecimal.ZERO;
        }
        long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataPrevistaDevolucao(), hoje);
        PoliticaLeitorStrategy politica = politicaLeitorResolver.resolver(leitor.getTipo());
        return politica.valorMultaDiaria().multiply(BigDecimal.valueOf(diasAtraso));
    }

    private EmprestimoModel finalizarDevolucao(EmprestimoModel emprestimo, LocalDate dataDevolucao, BigDecimal multa) {
        emprestimo.setDataDevolucao(dataDevolucao);
        emprestimo.setValorMulta(multa);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        return emprestimoRepository.save(emprestimo);
    }

    private boolean estaAtrasado(EmprestimoModel emprestimo, LocalDate hoje) {
        return StatusEmprestimo.ATIVO.equals(emprestimo.getStatus())
                && emprestimo.getDataPrevistaDevolucao().isBefore(hoje);
    }

    private EmprestimoResponse toResponse(EmprestimoModel emprestimo) {
        LivroModel livro = buscarLivroOuFalhar(emprestimo.getLivroId());
        LeitorModel leitor = buscarLeitorOuFalhar(emprestimo.getLeitorId());
        return EmprestimoResponse.de(emprestimo, livro, leitor);
    }

    private EmprestimoModel buscarEmprestimoOuFalhar(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo com ID " + id + " não encontrado."));
    }

    private LeitorModel buscarLeitorOuFalhar(Long id) {
        return leitorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leitor com ID " + id + " não encontrado."));
    }

    private LivroModel buscarLivroOuFalhar(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro com ID " + id + " não encontrado."));
    }
}