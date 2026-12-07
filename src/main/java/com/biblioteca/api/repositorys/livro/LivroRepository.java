package com.biblioteca.api.repositorys.livro;

import com.biblioteca.api.models.livro.LivroModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface LivroRepository extends JpaRepository<LivroModel, Long>, JpaSpecificationExecutor<LivroModel> {

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    boolean existsByCategoriaId(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "autores"})
    Optional<LivroModel> findComDetalhesById(Long id);

    @Override
    @EntityGraph(attributePaths = {"categoria"})
    Page<LivroModel> findAll(Specification<LivroModel> spec, Pageable pageable);
}