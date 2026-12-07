package com.biblioteca.api.services;

import com.biblioteca.api.dto.responses.LivroRankingResponse;
import com.biblioteca.api.repositorys.emprestimo.EmprestimoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final EmprestimoRepository emprestimoRepository;

    public RelatorioService(EmprestimoRepository emprestimoRepository) {
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<LivroRankingResponse> livrosMaisEmprestados(int limite) {
        int limiteValido = Math.max(1, Math.min(limite, 100));
        return emprestimoRepository.buscarMaisEmprestados(PageRequest.of(0, limiteValido));
    }
}