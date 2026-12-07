package com.biblioteca.api.dto.requests;

import com.biblioteca.api.models.leitor.Endereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoRequest(
        @NotBlank(message = "O logradouro é obrigatório")
        @Size(max = 150, message = "O logradouro deve ter no máximo 150 caracteres")
        String logradouro,

        @NotBlank(message = "A cidade é obrigatória")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "A UF é obrigatória")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "A UF deve conter exatamente 2 letras")
        String uf,

        @NotBlank(message = "O CEP é obrigatório")
        @Pattern(regexp = "^\\d{8}$", message = "O CEP deve conter exatamente 8 dígitos numéricos")
        String cep
) {
    public Endereco paraEntidade() {
        return new Endereco(logradouro, cidade, uf.toUpperCase(), cep);
    }
}