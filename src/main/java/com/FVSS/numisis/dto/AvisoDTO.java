package com.FVSS.numisis.dto;

import java.time.LocalDateTime;

public record AvisoDTO(
		Long id,
		String titulo,
		String conteudo,
		String imagemUrl,
		LocalDateTime dataPublicacao) {
}
