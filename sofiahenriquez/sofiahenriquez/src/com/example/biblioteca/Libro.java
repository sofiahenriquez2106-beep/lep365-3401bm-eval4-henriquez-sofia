package com.example.biblioteca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.util.Map;

@Entity
public class Libro extends MaterialBiblioteca implements Prestable {

    @Column(length = 120)
    private String autor;

    protected Libro() {
    }

    public Libro(String codigo, String titulo, int anioPublicacion, int paginas, String autor, boolean disponible) {
        super(codigo, titulo, anioPublicacion, paginas);
        this.autor = autor;
        setDisponible(disponible);
    }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    @Override
    public String tipo() { return "Libro"; }

    @Override
    public boolean prestar() {
        if (!estaDisponible() || isDanado()) return false;
        setDisponible(false);
        return true;
    }

    @Override
    public boolean devolver() {
        if (estaDisponible()) return false;
        setDisponible(true);
        return true;
    }

    @Override
    public boolean estaDisponible() { return isDisponible(); }

    @Override
    public String ficha() {
        String estado = Map.of(true, "Disponible", false, "Prestado").get(isDisponible());
        return String.format("Tipo: %-8s | Código: %-10s | Año: %d | Pág: %d | Título: %s | Autor: %s | Estado: %s",
                tipo(), getCodigo(), getAnioPublicacion(), getPaginas(), getTitulo(), autor, estado);
    }
}

