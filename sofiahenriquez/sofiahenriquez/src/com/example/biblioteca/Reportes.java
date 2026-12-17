package com.example.biblioteca;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Reportes {
    private final List<MaterialBiblioteca> materiales;
    private final List<Prestamo> prestamos;

    public Reportes(List<MaterialBiblioteca> materiales, List<Prestamo> prestamos) {
        this.materiales = List.copyOf(materiales);
        this.prestamos = List.copyOf(prestamos);
    }

    public List<MaterialBiblioteca> porTipoYAnio(String tipo, int desde, int hasta) {
        String filtroTipo = Optional.ofNullable(tipo).map(String::trim).orElse("");
        return materiales.stream()
                .filter(m -> m.tipo().equalsIgnoreCase(filtroTipo))
                .filter(m -> m.getAnioPublicacion() >= desde && m.getAnioPublicacion() <= hasta)
                .sorted(Comparator.comparing(MaterialBiblioteca::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<AutorConteo> topAutores(int n) {
        return materiales.stream()
                .filter(Libro.class::isInstance)
                .map(Libro.class::cast)
                .collect(Collectors.groupingBy(Libro::getAutor, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new AutorConteo(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(AutorConteo::cantidad).reversed()
                        .thenComparing(AutorConteo::autor, String.CASE_INSENSITIVE_ORDER))
                .limit(Math.max(0,n))
                .toList();
    }
    public Map<Integer, Double> promedioPaginasPorDecada() {
        return materiales.stream()
                .collect(Collectors.groupingBy(
                        m -> (m.getAnioPublicacion() / 10) * 10,
                        TreeMap::new,
                        Collectors.averagingInt(MaterialBiblioteca::getPaginas)
                ));
    }

    public ResumenDisponibilidad resumenDisponibilidad() {
        long disponibles = materiales.stream()
                .filter(Prestable.class::isInstance)
                .map(Prestable.class::cast)
                .filter(Prestable::estaDisponible)
                .count();

        long prestados = materiales.stream()
                .filter(Prestable.class::isInstance)
                .map(Prestable.class::cast)
                .filter(p -> !p.estaDisponible())
                .count();

        long noPrestables = materiales.stream()
                .filter(m -> !(m instanceof Prestable))
                .count();

        long totalPrestables = disponibles + prestados;
        double porcentajePrestados = Optional.of(totalPrestables)
                .filter(total -> total > 0)
                .map(total -> Math.round(((prestados * 100.0) / total) * 10.0) / 10.0)
                .orElse(0.0);

        return new ResumenDisponibilidad(disponibles, prestados, noPrestables, porcentajePrestados);
    }

    public List<MaterialBiblioteca> buscar(String texto) {
        String consulta = Optional.ofNullable(texto).map(t -> t.trim().toLowerCase()).orElse("");
        return materiales.stream()
                .filter(m -> m.getTitulo().toLowerCase().contains(consulta)
                        || (m instanceof Libro libro && libro.getAutor().toLowerCase().contains(consulta)))
                .sorted(Comparator.comparing(MaterialBiblioteca::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<MaterialBiblioteca> masLargo() {
        return materiales.stream()
                .max(Comparator.comparingInt(MaterialBiblioteca::getPaginas));
    }

    public int totalPaginas() {
        return materiales.stream()
                .mapToInt(MaterialBiblioteca::getPaginas)
                .sum();
    }

    public List<UsuarioConteo> topUsuarios(int n) {
        return prestamos.stream()
                .collect(Collectors.groupingBy(Prestamo::usuario, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new UsuarioConteo(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(UsuarioConteo::cantidad).reversed()
                        .thenComparing(UsuarioConteo::usuario, String.CASE_INSENSITIVE_ORDER))
                .limit(Math.max(0, n))
                .toList();
    }

    public String exportarReporte() {
        return materiales.stream()
                .map(MaterialBiblioteca::ficha)
                .collect(Collectors.joining(System.lineSeparator()));
    }
}

