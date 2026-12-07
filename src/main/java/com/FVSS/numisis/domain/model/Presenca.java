package com.FVSS.numisis.domain.model;

import com.FVSS.numisis.domain.enums.StatusPresenca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "presenca", uniqueConstraints = @UniqueConstraint(columnNames = { "aula_id", "historico_disciplina_id" }))
@Getter
@Setter
public class Presenca {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "aula_id", nullable = false)
	private Aula aula;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "historico_disciplina_id", nullable = false)
	private HistoricoDisciplina historico;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private StatusPresenca status;

	@Column(name = "observacao")
	private String observacao;
}
