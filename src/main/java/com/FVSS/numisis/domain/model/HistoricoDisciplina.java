package com.FVSS.numisis.domain.model;

import org.hibernate.annotations.Formula;

import com.FVSS.numisis.domain.enums.StatusHistorico;
import com.fasterxml.jackson.annotation.JsonProperty;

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
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "historico_disciplina")
@Getter
@Setter
public class HistoricoDisciplina {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nota_1")
	private Double nota1;

	@Column(name = "nota_2")
	private Double nota2;

	// Calculado a partir das chamadas (inclui faltas justificadas). Somente leitura.
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@Formula("(select count(*) from presenca p where p.historico_disciplina_id = id and p.status <> 'PRESENTE')")
	private Integer faltas;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "aluno_id")
	private Aluno aluno;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "turma_id")
	private Turma turma;

	@Enumerated(EnumType.STRING)
	@Column(name = "situacao")
	private StatusHistorico situacao;

	public HistoricoDisciplina() {
	}

	// Um registro recém-criado ainda não passou pela consulta que calcula o total.
	public Integer getFaltas() {
		return faltas != null ? faltas : 0;
	}

	@Transient
	public String getDisciplina() {
		return turma != null ? turma.getDisciplinaNome() : null;
	}

	@Transient
	public String getProfessorNome() {
		return turma != null ? turma.getProfessorNome() : null;
	}

	@Transient
	public Long getAlunoId() {
		return aluno != null ? aluno.getId() : null;
	}

	@Transient
	public String getAlunoNome() {
		return aluno != null ? aluno.getNome() : null;
	}

	@Transient
	public Integer getAno() {
		return turma != null ? turma.getAno() : null;
	}

	@Transient
	public Integer getSemestre() {
		return turma != null ? turma.getSemestre() : null;
	}

}
