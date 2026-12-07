package com.FVSS.numisis.dto;

import java.time.LocalDate;

public record ChamadaResumoDTO(LocalDate data, long presentes, long faltas) {
}
