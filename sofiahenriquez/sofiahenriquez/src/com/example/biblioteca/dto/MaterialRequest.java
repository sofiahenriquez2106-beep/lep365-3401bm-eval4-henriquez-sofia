package com.example.biblioteca.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record MaterialRequest(
        @NotBlank(message = "El código es obligatorio")
        String codigo,

        @NotBlank(message = "El título es obligatorio")
        String titulo,

        @NotBlank(message = "El tipo es obligatorio (LIBRO o REVISTA)")
        String tipo,

        @Min(value = 0, message = "El año de publicación debe ser mayor o igual a 0")
        int anioPublicacion,

        @Min(value = 0, message = "Las páginas deben ser mayores o iguales a 0")
        int paginas,

        Boolean disponible,
        Boolean danado,
        String autor,

        @Min(value = 0, message = "El número debe ser mayor o igual a 0")
        Integer numero,

        String periodicidad
) {}

