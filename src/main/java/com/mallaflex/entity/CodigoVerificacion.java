package com.mallaflex.entity;

import java.time.LocalDateTime;

public record CodigoVerificacion(
    Long id,
    Long usuarioId,
    String codigoHash,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaExpiracion,
    boolean usado,
    int intentos
) {}