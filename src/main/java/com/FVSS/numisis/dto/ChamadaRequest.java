package com.FVSS.numisis.dto;

import java.util.List;

import com.FVSS.numisis.domain.enums.StatusPresenca;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadaRequest(@NotEmpty List<@NotNull @Valid Item> presencas) {

    public record Item(
            @NotNull Long historicoId,
            @NotNull StatusPresenca status,
            @Size(max = 255) String observacao) {
    }
}
