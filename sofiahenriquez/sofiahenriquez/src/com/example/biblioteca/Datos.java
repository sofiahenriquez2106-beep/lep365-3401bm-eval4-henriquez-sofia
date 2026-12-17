package com.example.biblioteca;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class Datos {

    private Datos() {
    }

    public static List<MaterialBiblioteca> materialesIniciales() {
        List<MaterialBiblioteca> materiales = new ArrayList<>();

        materiales.add(new Libro("LIB-001", "Cien años de soledad", 1967, 471, "Gabriel García Márquez", false));
        materiales.add(new Libro("LIB-002", "El amor en los tiempos del cólera", 1985, 368, "Gabriel García Márquez", true));
        materiales.add(new Libro("LIB-003", "Crónica de una muerte anunciada", 1981, 120, "Gabriel García Márquez", false));
        materiales.add(new Libro("LIB-004", "La casa de los espíritus", 1982, 433, "Isabel Allende", true));
        materiales.add(new Libro("LIB-005", "Eva Luna", 1987, 360, "Isabel Allende", true));
        materiales.add(new Libro("LIB-006", "Rayuela", 1963, 600, "Julio Cortázar", false));
        materiales.add(new Libro("LIB-007", "Ficciones", 1944, 174, "Jorge Luis Borges", true));
        materiales.add(new Libro("LIB-008", "El Aleph", 1949, 146, "Jorge Luis Borges", true));
        materiales.add(new Libro("LIB-009", "Pedagogía del oprimido", 1968, 240, "Paulo Freire", true));
        materiales.add(new Libro("LIB-010", "Los ríos profundos", 1958, 320, "José María Arguedas", true));

        materiales.add(new Revista("REV-001", "Revista Semana", 2024, 80, 1500, "Semanal"));
        materiales.add(new Revista("REV-002", "National Geographic", 2023, 120, 45, "Mensual"));
        materiales.add(new Revista("REV-003", "Muy Interesante", 2022, 100, 388, "Mensual"));
        materiales.add(new Revista("REV-004", "Revista Credencial", 2021, 90, 300, "Mensual"));
        materiales.add(new Revista("REV-005", "Ciencia Hoy", 2020, 70, 12, "Bimestral"));

        return List.copyOf(materiales);
    }

    public static List<Prestamo> prestamosIniciales() {
        List<Prestamo> prestamos = new ArrayList<>();

        prestamos.add(new Prestamo("1001", "Ana", "LIB-001", LocalDate.of(2026, 11, 20)));
        prestamos.add(new Prestamo("1001", "Ana", "LIB-004", LocalDate.of(2026, 11, 25)));
        prestamos.add(new Prestamo("1002", "Luis", "LIB-002", LocalDate.of(2026, 11, 18)));
        prestamos.add(new Prestamo("1002", "Luis", "LIB-006", LocalDate.of(2026, 11, 22)));
        prestamos.add(new Prestamo("1002", "Luis", "LIB-009", LocalDate.of(2026, 11, 29)));
        prestamos.add(new Prestamo("1003", "Marta", "LIB-003", LocalDate.of(2026, 11, 19)));
        prestamos.add(new Prestamo("1003", "Marta", "LIB-007", LocalDate.of(2026, 11, 24)));
        prestamos.add(new Prestamo("1003", "Marta", "LIB-008", LocalDate.of(2026, 11, 28)));
        prestamos.add(new Prestamo("1004", "Pedro", "LIB-005", LocalDate.of(2026, 11, 26)));

        return List.copyOf(prestamos);
    }
}








