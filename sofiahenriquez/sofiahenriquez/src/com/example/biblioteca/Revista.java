package com.example.biblioteca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Revista extends MaterialBiblioteca {

    private int numero;

    @Column(length = 60)
    private String periodicidad;

    protected Revista() {
    }

    public Revista(String codigo, String titulo, int anioPublicacion, int paginas, int numero, String periodicidad) {
        super(codigo, titulo, anioPublicacion, paginas);
        this.numero = numero;
        this.periodicidad = periodicidad;
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getPeriodicidad() { return periodicidad; }
    public void setPeriodicidad(String periodicidad) { this.periodicidad = periodicidad; }

    @Override
    public String tipo() { return "Revista"; }

    @Override
    public String ficha() {
        return String.format("Tipo: %-8s | Código: %-10s | Año: %d | Pág: %d | Título: %s | Periodicidad: %s",
                tipo(), getCodigo(), getAnioPublicacion(), getPaginas(), getTitulo(), periodicidad);
    }
}




