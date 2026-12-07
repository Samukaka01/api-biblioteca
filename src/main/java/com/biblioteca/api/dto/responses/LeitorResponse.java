package com.biblioteca.api.dto.responses;

import com.biblioteca.api.models.leitor.LeitorModel;
import com.biblioteca.api.models.leitor.TipoLeitor;

import java.time.LocalDateTime;

public record LeitorResponse(
        Long id,
        String nome,
        String email,
        TipoLeitor tipo,
        EnderecoResponse endereco,
        LocalDateTime criadoEm
) {
    public static LeitorResponse de(LeitorModel leitor) {
        return new LeitorResponse(
                leitor.getId(),
                leitor.getNome(),
                leitor.getEmail(),
                leitor.getTipo(),
                EnderecoResponse.de(leitor.getEndereco()),
                leitor.getCriadoEm()
        );
    }
}