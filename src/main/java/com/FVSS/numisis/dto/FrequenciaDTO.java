package com.FVSS.numisis.dto;

import java.time.LocalDate;
import java.util.List;

import com.FVSS.numisis.domain.enums.StatusPresenca;

// `faltas` inclui as justificadas.
public record FrequenciaDTO(
        Long historicoId,
        int totalAulas,
        long faltas,
        long faltasJustificadas,
        List<Item> presencas) {

    public record Item(LocalDate data, StatusPresenca status, String observacao) {
    }
}
