package com.biblioteca.api.repositorys.emprestimo;

import com.biblioteca.api.dto.responses.LivroRankingResponse;
import com.biblioteca.api.models.emprestimo.EmprestimoModel;
import com.biblioteca.api.models.emprestimo.StatusEmprestimo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<EmprestimoModel, Long> {

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Optional<EmprestimoModel> findComDetalhesById(Long id);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    @Query("""
            select e from EmprestimoModel e
            where (:leitorId is null or e.leitor.id = :leitorId)
              and (:status is null or e.status = :status)
            """)
    Page<EmprestimoModel> buscarComFiltros(
            @Param("leitorId") Long leitorId,
            @Param("status") StatusEmprestimo status,
            Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    @Query("""
            select e from EmprestimoModel e
            where e.status = com.biblioteca.api.models.emprestimo.StatusEmprestimo.ATIVO
              and e.dataPrevistaDevolucao < :hoje
            """)
    Page<EmprestimoModel> buscarAtrasados(@Param("hoje") LocalDate hoje, Pageable pageable);

    @Query("""
            select new com.biblioteca.api.dto.responses.LivroRankingResponse(
                l.id, l.titulo, count(e)
            )
            from EmprestimoModel e
            join e.livro l
            group by l.id, l.titulo
            order by count(e) desc
            """)
    List<LivroRankingResponse> buscarMaisEmprestados(Pageable limite);

    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    boolean existsByLeitorIdAndStatusAndDataPrevistaDevolucaoBefore(
            Long leitorId, StatusEmprestimo status, LocalDate data);

    boolean existsByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    boolean existsByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    default boolean existeEmprestimoAtivoPorLivroId(Long livroId) {
        return existsByLivroIdAndStatus(livroId, StatusEmprestimo.ATIVO);
    }

    default boolean existeEmprestimoAtivoPorLeitorId(Long leitorId) {
        return existsByLeitorIdAndStatus(leitorId, StatusEmprestimo.ATIVO);
    }
}