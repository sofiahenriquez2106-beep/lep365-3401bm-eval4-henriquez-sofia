package com.example.biblioteca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.io.Serializable;

@Entity
@Table(name = "materiales")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class MaterialBiblioteca implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false)
    private int anioPublicacion;

    @Column(nullable = false)
    private int paginas;

    @Column(nullable = false)
    private boolean disponible = true;

    @Column(nullable = false)
    private boolean danado = false;

    protected MaterialBiblioteca() {
    }

    protected MaterialBiblioteca(String codigo, String titulo, int anioPublicacion, int paginas) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
        this.paginas = paginas;
        this.disponible = true;
        this.danado = false;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public int getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(int anioPublicacion) { this.anioPublicacion = anioPublicacion; }

    public int getPaginas() { return paginas; }
    public void setPaginas(int paginas) { this.paginas = paginas; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public boolean isDanado() { return danado; }
    public void setDanado(boolean danado) { this.danado = danado; }

    public abstract String tipo();
    public abstract String ficha();
}


