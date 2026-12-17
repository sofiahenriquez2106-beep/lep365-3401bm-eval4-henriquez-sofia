package com.example.biblioteca.dto;

public record MaterialResponse(
        String codigo,
        String titulo,
        String tipo,
        int anioPublicacion,
        int paginas,
        boolean disponible,
        boolean danado,
        String autor,
        Integer numero,
        String periodicidad
) {}