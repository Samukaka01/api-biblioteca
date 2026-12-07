package com.biblioteca.api.dto.responses;

public record LivroRankingResponse(
        Long livroId,
        String titulo,
        Long totalEmprestimos
) {}