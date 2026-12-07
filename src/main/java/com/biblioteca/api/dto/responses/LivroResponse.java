package com.biblioteca.api.dto.responses;

import com.biblioteca.api.models.autor.AutorModel;
import com.biblioteca.api.models.livro.LivroModel;

import java.util.List;

public record LivroResponse(
        Long id,
        String titulo,
        String isbn,
        Integer anoPublicacao,
        String categoria,
        List<String> autores,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel
) {
    public static LivroResponse de(LivroModel livro) {
        List<String> nomesAutores = livro.getAutores().stream()
                .map(AutorModel::getNome)
                .sorted()
                .toList();

        return new LivroResponse(
                livro.getId(),
                livro.getTitulo(),
                livro.getIsbn(),
                livro.getAnoPublicacao(),
                livro.getCategoria().getNome(),
                nomesAutores,
                livro.getQuantidadeTotal(),
                livro.getQuantidadeDisponivel()
        );
    }
}