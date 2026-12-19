package com.campestre.backend.dto;

import java.util.UUID;
import java.time.LocalDateTime;

public record AdminPerfilResponse (
    UUID id,
    String nombre,
    String email,
    String rol,
    LocalDateTime creadoEn
) {}