package com.FVSS.numisis.infrastructure.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.FVSS.numisis.domain.model.Aula;

public interface AulaRepository extends JpaRepository<Aula, Long> {

    Optional<Aula> findByTurma_IdAndData(Long turmaId, LocalDate data);

    Page<Aula> findByTurma_IdOrderByDataDesc(Long turmaId, Pageable pageable);

    List<Aula> findByTurma_Id(Long turmaId);
}
