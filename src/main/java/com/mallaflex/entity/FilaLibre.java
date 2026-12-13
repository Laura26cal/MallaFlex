package com.mallaflex.entity;



// Intento de una materia de libre elección (código LE-*) en el semestre (matrícula) en que se cursó
public record FilaLibre(
    String codigo, 
    String nombre, 
    Integer creditos, 
    Integer matricula, 
    String estado
) {}