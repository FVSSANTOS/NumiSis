package com.FVSS.numisis.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

// Uma aula com chamada registrada. Existe no máximo uma por turma e data.
@Entity
@Table(name = "aula", uniqueConstraints = @UniqueConstraint(columnNames = { "turma_id", "data_aula" }))
@Getter
@Setter
public class Aula {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "turma_id", nullable = false)
	private Turma turma;

	@Column(name = "data_aula", nullable = false)
	private LocalDate data;

	// Quem salvou a chamada por último (sem FK, para não impedir a exclusão do usuário).
	@Column(name = "registrado_por")
	private Long registradoPor;

	@Column(name = "registrado_em")
	private LocalDateTime registradoEm;

	@OneToMany(mappedBy = "aula", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Presenca> presencas = new ArrayList<>();
}
