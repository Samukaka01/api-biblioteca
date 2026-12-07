package com.biblioteca.api.dto.responses;

import com.biblioteca.api.models.leitor.Endereco;

public record EnderecoResponse(
        String logradouro,
        String cidade,
        String uf,
        String cep
) {
    public static EnderecoResponse de(Endereco endereco) {
        return new EnderecoResponse(
                endereco.getLogradouro(),
                endereco.getCidade(),
                endereco.getUf(),
                endereco.getCep()
        );
    }
}