package com.biblioteca.api.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record LivroRequest(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres")
        String titulo,

        @NotBlank(message = "O ISBN é obrigatório")
        @Pattern(regexp = "^\\d{13}$", message = "O ISBN deve ter exatamente 13 dígitos numéricos")
        String isbn,

        @NotNull(message = "O ano de publicação é obrigatório")
        @Min(value = 1450, message = "O ano de publicação deve ser a partir de 1450")
        Integer anoPublicacao,

        @NotNull(message = "A quantidade total é obrigatória")
        @Min(value = 1, message = "A quantidade total deve ser maior que zero")
        Integer quantidadeTotal,

        @NotNull(message = "A categoria é obrigatória")
        Long categoriaId,

        @NotEmpty(message = "O livro deve ter pelo menos um autor")
        Set<@NotNull Long> autoresIds
) {}