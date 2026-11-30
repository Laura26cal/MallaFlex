package com.mallaflex.entity;

public record Usuario(
    Long id,
    String nombre,
    String correo,
    String password,
    String rol,
    String carreraCodigo,
    boolean correoVerificado
) {
    public Usuario(
        Long id,
        String nombre,
        String correo,
        String password,
        String rol,
        String carreraCodigo
    ) {
        this(id, nombre, correo, password, rol, carreraCodigo, false);
    }
}