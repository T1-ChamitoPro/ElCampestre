package com.campestre.backend.dto;

import java.util.UUID;

import com.campestre.backend.model.TipoAliado;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AliadoRequest(
            @NotNull UUID sedeId,
            @NotBlank String nombre,
            @NotNull TipoAliado tipo,
            Boolean tieneMenu,
            String descripcion,
            String fechaHorario,
            String imagenUrl,
            Boolean activo
    ) {}