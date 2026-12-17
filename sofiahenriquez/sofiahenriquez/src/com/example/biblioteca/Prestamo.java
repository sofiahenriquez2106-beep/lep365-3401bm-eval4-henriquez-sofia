package com.example.biblioteca;

import java.time.LocalDate;

public record Prestamo(String cedula, String usuario, String codigoMaterial, LocalDate fecha) {
}