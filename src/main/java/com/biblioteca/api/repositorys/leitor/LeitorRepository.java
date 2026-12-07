package com.biblioteca.api.repositorys.leitor;

import com.biblioteca.api.models.leitor.LeitorModel;
import com.biblioteca.api.models.leitor.TipoLeitor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeitorRepository extends JpaRepository<LeitorModel, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            select l from LeitorModel l
            where (:nome is null or lower(l.nome) like lower(concat('%', :nome, '%')))
              and (:tipo is null or l.tipo = :tipo)
            """)
    Page<LeitorModel> buscarComFiltros(
            @Param("nome") String nome,
            @Param("tipo") TipoLeitor tipo,
            Pageable pageable);
}