package com.FVSS.numisis.infrastructure.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.FVSS.numisis.domain.model.Presenca;

public interface PresencaRepository extends JpaRepository<Presenca, Long> {

    @Query("SELECT p FROM Presenca p JOIN FETCH p.aula a WHERE p.historico.id = :historicoId ORDER BY a.data DESC")
    List<Presenca> listarDoHistorico(@Param("historicoId") Long historicoId);

    @Query("SELECT COUNT(p) > 0 FROM Presenca p WHERE p.historico.id = :historicoId")
    boolean existeDoHistorico(@Param("historicoId") Long historicoId);

    @Modifying
    @Query("DELETE FROM Presenca p WHERE p.historico.id = :historicoId")
    void excluirDoHistorico(@Param("historicoId") Long historicoId);
}
