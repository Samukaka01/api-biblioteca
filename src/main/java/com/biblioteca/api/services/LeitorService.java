package com.biblioteca.api.services;

import com.biblioteca.api.dto.requests.LeitorRequest;
import com.biblioteca.api.dto.responses.LeitorResponse;
import com.biblioteca.api.exceptions.ResourceNotFoundException;
import com.biblioteca.api.models.leitor.LeitorModel;
import com.biblioteca.api.models.leitor.TipoLeitor;
import com.biblioteca.api.repositorys.emprestimo.EmprestimoRepository;
import com.biblioteca.api.repositorys.leitor.LeitorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LeitorService {

    private final LeitorRepository repository;
    private final EmprestimoRepository emprestimoRepository;

    public LeitorService(LeitorRepository repository, EmprestimoRepository emprestimoRepository) {
        this.repository = repository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public Page<LeitorResponse> listar(String nome, TipoLeitor tipo, Pageable pageable) {
        String filtroNome = (nome == null || nome.isBlank()) ? null : nome;
        return repository.buscarComFiltros(filtroNome, tipo, pageable).map(LeitorResponse::de);
    }

    public LeitorResponse buscarPorId(Long id) {
        LeitorModel leitor = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leitor com ID " + id + " não encontrado."));
        return LeitorResponse.de(leitor);
    }

    @Transactional
    public LeitorResponse criar(LeitorRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalStateException("Já existe um leitor cadastrado com o e-mail " + request.email());
        }

        LeitorModel leitor = new LeitorModel();
        leitor.setNome(request.nome());
        leitor.setEmail(request.email());
        leitor.setTipo(request.tipo());
        leitor.setEndereco(request.endereco().paraEntidade());

        return LeitorResponse.de(repository.save(leitor));
    }

    @Transactional
    public LeitorResponse atualizar(Long id, LeitorRequest request) {
        LeitorModel leitorExistente = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leitor com ID " + id + " não encontrado para atualização."));

        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new IllegalStateException("O e-mail " + request.email() + " já pertence a outro leitor.");
        }

        leitorExistente.setNome(request.nome());
        leitorExistente.setEmail(request.email());
        leitorExistente.setTipo(request.tipo());
        leitorExistente.setEndereco(request.endereco().paraEntidade());

        return LeitorResponse.de(leitorExistente);
    }

    @Transactional
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Leitor com ID " + id + " não encontrado para remoção.");
        }

        if (emprestimoRepository.existeEmprestimoAtivoPorLeitorId(id)) {
            throw new IllegalStateException("Não é possível remover o leitor ID " + id + " pois existem empréstimos ativos.");
        }

        repository.deleteById(id);
    }
}