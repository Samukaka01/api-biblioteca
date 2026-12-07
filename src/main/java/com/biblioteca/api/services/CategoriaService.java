package com.biblioteca.api.services;

import com.biblioteca.api.dto.requests.CategoriaRequest;
import com.biblioteca.api.dto.responses.CategoriaResponse;
import com.biblioteca.api.exceptions.ResourceNotFoundException;
import com.biblioteca.api.models.categoria.CategoriaModel;
import com.biblioteca.api.repositorys.categoria.CategoriaRepository;
import com.biblioteca.api.repositorys.livro.LivroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository repository;
    private final LivroRepository livroRepository;

    public CategoriaService(CategoriaRepository repository, LivroRepository livroRepository) {
        this.repository = repository;
        this.livroRepository = livroRepository;
    }

    public Page<CategoriaResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(CategoriaResponse::de);
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest request) {
        if (repository.existsByNomeIgnoreCase(request.nome())) {
            throw new IllegalStateException("Já existe uma categoria cadastrada com o nome " + request.nome());
        }

        CategoriaModel categoria = new CategoriaModel();
        categoria.setNome(request.nome());
        categoria.setDescricao(request.descricao());

        return CategoriaResponse.de(repository.save(categoria));
    }

    @Transactional
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Categoria com ID " + id + " não encontrada.");
        }

        if (livroRepository.existsByCategoriaId(id)) {
            throw new IllegalStateException("Não é possível remover a categoria ID " + id + " pois existem livros vinculados.");
        }

        repository.deleteById(id);
    }
}