package com.biblioteca.api.dto.responses;

import com.biblioteca.api.models.categoria.CategoriaModel;

public record CategoriaResponse(
        Long id,
        String nome,
        String descricao
) {
    public static CategoriaResponse de(CategoriaModel categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}