package com.biblioteca.api.repositorys.categoria;

import com.biblioteca.api.models.categoria.CategoriaModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<CategoriaModel, Long> {

    boolean existsByNomeIgnoreCase(String nome);
}