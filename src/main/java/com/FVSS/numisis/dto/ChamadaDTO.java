package com.FVSS.numisis.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.FVSS.numisis.domain.enums.StatusPresenca;

public record ChamadaDTO(
        Long turmaId,
        LocalDate data,
        boolean realizada,
        LocalDateTime registradoEm,
        List<Item> presencas) {

    public record Item(
            Long historicoId,
            Long alunoId,
            String alunoNome,
            StatusPresenca status,
            String observacao) {
    }
}
