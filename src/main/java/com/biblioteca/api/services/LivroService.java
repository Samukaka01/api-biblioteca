package com.biblioteca.api.services;

import com.biblioteca.api.dto.requests.LivroRequest;
import com.biblioteca.api.dto.responses.LivroResponse;
import com.biblioteca.api.exceptions.ResourceNotFoundException;
import com.biblioteca.api.models.autor.AutorModel;
import com.biblioteca.api.models.categoria.CategoriaModel;
import com.biblioteca.api.models.livro.LivroModel;
import com.biblioteca.api.repositorys.autor.AutorRepository;
import com.biblioteca.api.repositorys.categoria.CategoriaRepository;
import com.biblioteca.api.repositorys.emprestimo.EmprestimoRepository;
import com.biblioteca.api.repositorys.livro.LivroRepository;
import com.biblioteca.api.repositorys.livro.LivroSpecs;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LivroService {

    private final LivroRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final AutorRepository autorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(
            LivroRepository repository,
            CategoriaRepository categoriaRepository,
            AutorRepository autorRepository,
            EmprestimoRepository emprestimoRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
        this.autorRepository = autorRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public Page<LivroResponse> listar(
            String titulo,
            String autor,
            Long categoriaId,
            Boolean disponivel,
            Pageable pageable) {
        Specification<LivroModel> filtro = Specification.allOf(
                LivroSpecs.tituloContem(titulo),
                LivroSpecs.autorContem(autor),
                LivroSpecs.categoriaIgual(categoriaId),
                LivroSpecs.disponivel(disponivel)
        );
        return repository.findAll(filtro, pageable).map(LivroResponse::de);
    }

    public LivroResponse buscarPorId(Long id) {
        LivroModel livro = repository.findComDetalhesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro com ID " + id + " não encontrado."));
        return LivroResponse.de(livro);
    }

    @Transactional
    public LivroResponse criar(LivroRequest request) {
        if (repository.existsByIsbn(request.isbn())) {
            throw new IllegalStateException("Já existe um livro cadastrado com o ISBN " + request.isbn());
        }

        CategoriaModel categoria = buscarCategoria(request.categoriaId());
        Set<AutorModel> autores = buscarAutores(request.autoresIds());

        LivroModel livro = new LivroModel();
        livro.setTitulo(request.titulo());
        livro.setIsbn(request.isbn());
        livro.setAnoPublicacao(request.anoPublicacao());
        livro.setQuantidadeTotal(request.quantidadeTotal());
        livro.setQuantidadeDisponivel(request.quantidadeTotal());
        livro.setCategoria(categoria);
        livro.setAutores(autores);

        return LivroResponse.de(repository.save(livro));
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest request) {
        LivroModel livroExistente = repository.findComDetalhesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro com ID " + id + " não encontrado para atualização."));

        if (repository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new IllegalStateException("O ISBN " + request.isbn() + " já pertence a outro livro.");
        }

        int emprestados = livroExistente.getQuantidadeTotal() - livroExistente.getQuantidadeDisponivel();
        if (request.quantidadeTotal() < emprestados) {
            throw new IllegalStateException(
                    "A quantidade total (" + request.quantidadeTotal() + ") não pode ser menor que os exemplares emprestados (" + emprestados + ")."
            );
        }

        CategoriaModel categoria = buscarCategoria(request.categoriaId());
        Set<AutorModel> autores = buscarAutores(request.autoresIds());

        livroExistente.setTitulo(request.titulo());
        livroExistente.setIsbn(request.isbn());
        livroExistente.setAnoPublicacao(request.anoPublicacao());
        livroExistente.setQuantidadeTotal(request.quantidadeTotal());
        livroExistente.setQuantidadeDisponivel(request.quantidadeTotal() - emprestados);
        livroExistente.setCategoria(categoria);
        livroExistente.setAutores(autores);

        return LivroResponse.de(livroExistente);
    }

    @Transactional
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Livro com ID " + id + " não encontrado para remoção.");
        }

        if (emprestimoRepository.existeEmprestimoAtivoPorLivroId(id)) {
            throw new IllegalStateException("Não é possível remover o livro ID " + id + " pois existem empréstimos ativos.");
        }

        repository.deleteById(id);
    }

    private CategoriaModel buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria com ID " + categoriaId + " não encontrada."));
    }

    private Set<AutorModel> buscarAutores(Set<Long> autoresIds) {
        List<AutorModel> encontrados = autorRepository.findAllById(autoresIds);
        if (encontrados.size() != autoresIds.size()) {
            throw new ResourceNotFoundException("Um ou mais autores informados não foram encontrados.");
        }
        return new HashSet<>(encontrados);
    }
}