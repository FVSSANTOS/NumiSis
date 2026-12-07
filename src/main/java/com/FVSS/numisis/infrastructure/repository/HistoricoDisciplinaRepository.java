package com.FVSS.numisis.infrastructure.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.FVSS.numisis.domain.model.HistoricoDisciplina;

public interface HistoricoDisciplinaRepository extends JpaRepository<HistoricoDisciplina, Long> {

    @Query("SELECT hd FROM HistoricoDisciplina hd JOIN FETCH hd.aluno WHERE hd.turma.id = :turmaId")
    List<HistoricoDisciplina> listarAlunosDaTurma(@Param("turmaId") Long turmaId);

    
    @Query(value = "SELECT hd FROM HistoricoDisciplina hd JOIN FETCH hd.aluno JOIN FETCH hd.turma WHERE hd.aluno.id = :alunoId",
            countQuery = "SELECT COUNT(hd) FROM HistoricoDisciplina hd WHERE hd.aluno.id = :alunoId")
    Page<HistoricoDisciplina> findByAlunoId(@Param("alunoId") Long alunoId, Pageable pageable);

    @Query(value = "SELECT hd FROM HistoricoDisciplina hd JOIN FETCH hd.aluno JOIN FETCH hd.turma WHERE hd.turma.id = :turmaId",
            countQuery = "SELECT COUNT(hd) FROM HistoricoDisciplina hd WHERE hd.turma.id = :turmaId")
    Page<HistoricoDisciplina> findByTurmaId(@Param("turmaId") Long turmaId, Pageable pageable);
}
