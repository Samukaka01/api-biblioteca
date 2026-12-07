package com.biblioteca.api.controllers;

import com.biblioteca.api.dto.responses.LivroRankingResponse;
import com.biblioteca.api.services.RelatorioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/livros-mais-emprestados")
    public List<LivroRankingResponse> livrosMaisEmprestados(
            @RequestParam(defaultValue = "5") int limite) {
        return relatorioService.livrosMaisEmprestados(limite);
    }
}