package com.campestre.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record SedeRequest(
        @NotBlank String nombre,
        String direccion,
        String horario,
        Boolean activo
) {}