package com.biblioteca.api.models.leitor;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class LeitorModel {
    private Long id;
    private String nome;
    private String email;
    private TipoLeitor tipo;
}