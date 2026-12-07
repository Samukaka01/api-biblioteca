package com.biblioteca.api.dto.requests;

import com.biblioteca.api.models.leitor.TipoLeitor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeitorRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O e-mail informado é inválido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email,

        @NotNull(message = "O tipo de leitor é obrigatório")
        TipoLeitor tipo,

        @NotNull(message = "O endereço é obrigatório")
        @Valid
        EnderecoRequest endereco
) {}