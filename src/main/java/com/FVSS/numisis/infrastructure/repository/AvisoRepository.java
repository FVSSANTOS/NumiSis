package com.FVSS.numisis.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.FVSS.numisis.domain.model.Aviso;

public interface AvisoRepository extends JpaRepository<Aviso, Long> {
}
