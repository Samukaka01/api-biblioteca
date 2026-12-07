package com.biblioteca.api.dto.responses;

import com.biblioteca.api.models.autor.AutorModel;

public record AutorResponse(
        Long id,
        String nome,
        String nacionalidade
) {
    public static AutorResponse de(AutorModel autor) {
        return new AutorResponse(
                autor.getId(),
                autor.getNome(),
                autor.getNacionalidade()
        );
    }
}