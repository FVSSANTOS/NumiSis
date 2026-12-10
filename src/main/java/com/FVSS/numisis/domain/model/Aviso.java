package com.FVSS.numisis.domain.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "aviso")
@Getter
@Setter
public class Aviso {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "titulo", nullable = false)
	private String titulo;

	@Column(name = "conteudo", length = 2000)
	private String conteudo;

	// Chave do objeto no bucket (ex.: avisos/uuid.jpg). A URL é montada na resposta.
	@Column(name = "imagem_chave")
	private String imagemChave;

	@Column(name = "data_publicacao", nullable = false)
	private LocalDateTime dataPublicacao;

	public Aviso() {
	}
}
