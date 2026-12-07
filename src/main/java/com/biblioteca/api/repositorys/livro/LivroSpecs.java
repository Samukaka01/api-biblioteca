package com.biblioteca.api.repositorys.livro;

import com.biblioteca.api.models.autor.AutorModel;
import com.biblioteca.api.models.livro.LivroModel;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

public final class LivroSpecs {

    private LivroSpecs() {
    }

    public static Specification<LivroModel> tituloContem(String titulo) {
        return (raiz, consulta, cb) -> Objects.isNull(titulo) || titulo.isBlank()
                ? null
                : cb.like(cb.lower(raiz.get("titulo")), "%" + titulo.toLowerCase() + "%");
    }

    public static Specification<LivroModel> autorContem(String autor) {
        return (raiz, consulta, cb) -> {
            if (Objects.isNull(autor) || autor.isBlank()) {
                return null;
            }
            consulta.distinct(true);
            Join<LivroModel, AutorModel> autoresJoin = raiz.join("autores");
            return cb.like(cb.lower(autoresJoin.get("nome")), "%" + autor.toLowerCase() + "%");
        };
    }

    public static Specification<LivroModel> categoriaIgual(Long categoriaId) {
        return (raiz, consulta, cb) -> Objects.isNull(categoriaId)
                ? null
                : cb.equal(raiz.get("categoria").get("id"), categoriaId);
    }

    public static Specification<LivroModel> disponivel(Boolean disponivel) {
        return (raiz, consulta, cb) -> {
            if (Objects.isNull(disponivel)) {
                return null;
            }
            return disponivel
                    ? cb.greaterThan(raiz.get("quantidadeDisponivel"), 0)
                    : cb.equal(raiz.get("quantidadeDisponivel"), 0);
        };
    }
}