package com.campestre.backend.dto;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AliadoProductoRequest(
            @NotNull UUID aliadoId,
            @NotBlank String nombre,
            String descripcion,
            @NotNull @DecimalMin("0.0") BigDecimal precio,
            String imagenUrl
    ) {}
