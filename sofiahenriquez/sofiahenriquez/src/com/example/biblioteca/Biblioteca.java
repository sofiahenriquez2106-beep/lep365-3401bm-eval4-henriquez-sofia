package com.example.biblioteca;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Biblioteca {
    private final List<MaterialBiblioteca> materiales = new ArrayList<>();
    private final List<Prestamo> prestamos = new ArrayList<>();

    public Biblioteca() {
        this(false);
    }

    public Biblioteca(boolean vacia) {
        if (!vacia) {
            materiales.addAll(Datos.materialesIniciales());
            prestamos.addAll(Datos.prestamosIniciales());
        }
    }

    public List<MaterialBiblioteca> getMateriales() {
        return List.copyOf(materiales);
    }

    public List<Prestamo> getPrestamos() {
        return List.copyOf(prestamos);
    }

    public void establecerMateriales(List<MaterialBiblioteca> nuevosMateriales) {
        materiales.clear();
        if (nuevosMateriales != null) {
            for (MaterialBiblioteca m : nuevosMateriales) {
                if (m != null && buscar(m.getCodigo()).isEmpty()) {
                    materiales.add(m);
                }
            }
        }
    }

    public boolean agregarMaterial(MaterialBiblioteca material) {
        return Optional.ofNullable(material)
                .filter(m -> buscar(m.getCodigo()).isEmpty())
                .map(materiales::add)
                .orElse(false);
    }

    public boolean eliminarMaterial(String codigo) {
        if (codigo == null) {
            return false;
        }
        String limpio = codigo.trim();
        return materiales.removeIf(m -> m.getCodigo().equalsIgnoreCase(limpio));
    }

    public void registrarPrestamo(Prestamo prestamo) {
        Optional.ofNullable(prestamo).ifPresent(prestamos::add);
    }

    public Optional<MaterialBiblioteca> buscar(String codigo) {
        return Optional.ofNullable(codigo)
                .map(String::trim)
                .flatMap(cod -> materiales.stream()
                        .filter(m -> m.getCodigo().equalsIgnoreCase(cod))
                        .findFirst());
    }
}
