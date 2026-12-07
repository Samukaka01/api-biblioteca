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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@Transactional(readOnly = true)
public class EmprestimoService {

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

    public Page<EmprestimoResponse> listar(Long leitorId, Boolean ativos, Pageable pageable) {
        StatusEmprestimo status = ativos == null
                ? null
                : (ativos ? StatusEmprestimo.ATIVO : StatusEmprestimo.DEVOLVIDO);

        return emprestimoRepository.buscarComFiltros(leitorId, status, pageable)
                .map(this::toResponse);
    }

    public EmprestimoResponse buscarPorId(Long id) {
        EmprestimoModel emprestimo = buscarEmprestimoOuFalhar(id);
        return toResponse(emprestimo);
    }

    @Transactional
    public EmprestimoResponse realizarEmprestimo(EmprestimoRequest request) {
        LeitorModel leitor = buscarLeitorOuFalhar(request.leitorId());
        LivroModel livro = buscarLivroOuFalhar(request.livroId());
        LocalDate hoje = LocalDate.now(clock);
        PoliticaLeitorStrategy politica = politicaLeitorResolver.resolver(leitor.getTipo());

        validarDisponibilidadeLivro(livro);
        validarLeitorSemAtraso(leitor, hoje);
        validarLimiteEmprestimosLeitor(leitor, politica);

        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);

        EmprestimoModel salvo = criarESalvarEmprestimo(leitor, livro, hoje, politica);
        return EmprestimoResponse.de(salvo, livro, leitor);
    }

    @Transactional
    public EmprestimoResponse registrarDevolucao(Long id) {
        EmprestimoModel emprestimo = buscarEmprestimoOuFalhar(id);
        validarEmprestimoNaoDevolvido(emprestimo);

        LocalDate hoje = LocalDate.now(clock);
        LeitorModel leitor = emprestimo.getLeitor();
        LivroModel livro = emprestimo.getLivro();

        BigDecimal multa = calcularMulta(emprestimo, leitor, hoje);
        emprestimo.setDataDevolucao(hoje);
        emprestimo.setValorMulta(multa);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);

        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);

        return EmprestimoResponse.de(emprestimo, livro, leitor);
    }

    public Page<EmprestimoResponse> listarAtrasados(Pageable pageable) {
        LocalDate hoje = LocalDate.now(clock);
        return emprestimoRepository.buscarAtrasados(hoje, pageable)
                .map(this::toResponse);
    }

    private void validarDisponibilidadeLivro(LivroModel livro) {
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new IllegalStateException("Não há exemplares disponíveis para o livro ID " + livro.getId() + ".");
        }
    }

    private void validarLeitorSemAtraso(LeitorModel leitor, LocalDate hoje) {
        boolean possuiAtraso = emprestimoRepository.existsByLeitorIdAndStatusAndDataPrevistaDevolucaoBefore(
                leitor.getId(), StatusEmprestimo.ATIVO, hoje);
        if (possuiAtraso) {
            throw new IllegalStateException("Leitor possui empréstimo em atraso e não pode realizar novos empréstimos.");
        }
    }

    private void validarLimiteEmprestimosLeitor(LeitorModel leitor, PoliticaLeitorStrategy politica) {
        long ativosLeitor = emprestimoRepository.countByLeitorIdAndStatus(leitor.getId(), StatusEmprestimo.ATIVO);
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
        EmprestimoModel novoEmprestimo = new EmprestimoModel();
        novoEmprestimo.setLeitor(leitor);
        novoEmprestimo.setLivro(livro);
        novoEmprestimo.setDataEmprestimo(hoje);
        novoEmprestimo.setDataPrevistaDevolucao(hoje.plusDays(politica.prazoEmDias()));
        novoEmprestimo.setValorMulta(BigDecimal.ZERO);
        novoEmprestimo.setStatus(StatusEmprestimo.ATIVO);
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

    private EmprestimoResponse toResponse(EmprestimoModel emprestimo) {
        return EmprestimoResponse.de(emprestimo, emprestimo.getLivro(), emprestimo.getLeitor());
    }

    private EmprestimoModel buscarEmprestimoOuFalhar(Long id) {
        return emprestimoRepository.findComDetalhesById(id)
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