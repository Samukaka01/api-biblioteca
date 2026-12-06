package com.biblioteca.api.services;

import com.biblioteca.api.dto.requests.AutorRequest;
import com.biblioteca.api.dto.responses.AutorResponse;
import com.biblioteca.api.models.autor.AutorModel;
import com.biblioteca.api.repositorys.autor.AutorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AutorService {

    private final AutorRepository repository;

    public AutorService(AutorRepository repository) {
        this.repository = repository;
    }

    public Page<AutorResponse> listar(String nome, Pageable pageable) {
        if (nome != null && !nome.isBlank()) {
            return repository.findByNomeContainingIgnoreCase(nome, pageable).map(AutorResponse::de);
        }
        return repository.findAll(pageable).map(AutorResponse::de);
    }

    @Transactional
    public AutorResponse criar(AutorRequest request) {
        AutorModel autor = new AutorModel();
        autor.setNome(request.nome());
        autor.setNacionalidade(request.nacionalidade());
        return AutorResponse.de(repository.save(autor));
    }
}