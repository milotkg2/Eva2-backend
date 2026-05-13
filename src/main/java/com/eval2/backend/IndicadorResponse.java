package com.eval2.backend;

public record IndicadorResponse(
    long id,
    String categoria,
    String nombre,
    double valor,
    double meta,
    String actualizado) {}
