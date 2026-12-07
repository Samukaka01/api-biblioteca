package com.biblioteca.api.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AutorRequest(
        @NotBlank(message = "O nome do autor é obrigatório")
        @Size(max = 100, message = "O nome do autor deve ter no máximo 100 caracteres")
        String nome,

        @Size(max = 60, message = "A nacionalidade deve ter no máximo 60 caracteres")
        String nacionalidade
) {}