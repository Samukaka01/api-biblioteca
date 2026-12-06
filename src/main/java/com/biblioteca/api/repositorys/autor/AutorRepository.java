package com.biblioteca.api.repositorys.autor;

import com.biblioteca.api.models.autor.AutorModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorRepository extends JpaRepository<AutorModel, Long> {

    Page<AutorModel> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
}