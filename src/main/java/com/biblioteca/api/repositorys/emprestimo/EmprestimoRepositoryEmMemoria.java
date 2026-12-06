package com.biblioteca.api.repositorys.emprestimo;

import com.biblioteca.api.models.emprestimo.EmprestimoModel;
import com.biblioteca.api.models.emprestimo.StatusEmprestimo;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class EmprestimoRepositoryEmMemoria implements EmprestimoRepository {

    private static final long SEQUENCIA_INICIAL = 0L;
    private static final long NENHUM_EMPRESTIMO = 0L;

    private final Map<Long, EmprestimoModel> armazenamento = new ConcurrentHashMap<>();
    private final AtomicLong sequenciaId = new AtomicLong(SEQUENCIA_INICIAL);

    @Override
    public List<EmprestimoModel> findAll() {
        return new ArrayList<>(armazenamento.values());
    }

    @Override
    public Optional<EmprestimoModel> findById(Long id) {
        return Optional.ofNullable(armazenamento.get(id));
    }

    @Override
    public long contarAtivosPorLivroId(Long livroId) {
        return armazenamento.values().stream()
                .filter(emprestimo -> livroId != null
                        && livroId.equals(emprestimo.getLivroId())
                        && StatusEmprestimo.ATIVO.equals(emprestimo.getStatus()))
                .count();
    }

    @Override
    public long contarAtivosPorLeitorId(Long leitorId) {
        return armazenamento.values().stream()
                .filter(emprestimo -> leitorId != null
                        && leitorId.equals(emprestimo.getLeitorId())
                        && StatusEmprestimo.ATIVO.equals(emprestimo.getStatus()))
                .count();
    }

    @Override
    public boolean existeEmprestimoAtivoPorLivroId(Long livroId) {
        return contarAtivosPorLivroId(livroId) > NENHUM_EMPRESTIMO;
    }

    @Override
    public boolean existeEmprestimoAtivoPorLeitorId(Long leitorId) {
        return contarAtivosPorLeitorId(leitorId) > NENHUM_EMPRESTIMO;
    }

    @Override
    public EmprestimoModel save(EmprestimoModel emprestimo) {
        if (emprestimo.getId() == null) {
            emprestimo.setId(sequenciaId.incrementAndGet());
        }
        armazenamento.put(emprestimo.getId(), emprestimo);
        return emprestimo;
    }
}