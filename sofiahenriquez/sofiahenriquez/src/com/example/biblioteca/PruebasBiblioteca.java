package com.example.biblioteca;

import java.util.List;

public class PruebasBiblioteca {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());

        assert !biblioteca.getMateriales().isEmpty() : "Debe haber materiales cargados";
        assert reportes.totalPaginas() > 0 : "Error en totalPaginas";
        assert reportes.masLargo().isPresent() : "Error en masLargo";
        assert new Reportes(List.of(), List.of()).masLargo().isEmpty() : "Error en masLargo con lista vacía";
        assert reportes.buscar("sin-coincidencia-123").isEmpty() : "Error en buscar sin resultados";

        System.out.println("Pruebas ejecutadas sin errores.");
    }
}
