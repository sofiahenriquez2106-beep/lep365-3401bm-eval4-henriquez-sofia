package com.example.biblioteca;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BibliotecaService {

    private final Biblioteca biblioteca;
    private final Repositorio repositorioPrincipal;
    private final Repositorio repositorioFallbackCsv;
    private final Path archivoBinario;
    private final Path archivoCsv;
    private final Path archivoReporte;

    public BibliotecaService(
            Biblioteca biblioteca,
            Repositorio repositorioPrincipal,
            Repositorio repositorioFallbackCsv,
            Path archivoBinario,
            Path archivoCsv,
            Path archivoReporte
    ) {
        this.biblioteca = biblioteca;
        this.repositorioPrincipal = repositorioPrincipal;
        this.repositorioFallbackCsv = repositorioFallbackCsv;
        this.archivoBinario = archivoBinario;
        this.archivoCsv = archivoCsv;
        this.archivoReporte = archivoReporte;
    }

    public String cargarInicial() {
        if (Files.exists(archivoBinario)) {
            try {
                List<MaterialBiblioteca> cargados = repositorioPrincipal.cargar();
                biblioteca.establecerMateriales(cargados);
                return "Catálogo cargado desde binario (" + archivoBinario + "). Total: "
                        + biblioteca.getMateriales().size();
            } catch (IOException e) {
                String aviso = "Aviso: no se pudo cargar el binario (" + e.getMessage()
                        + "). Se intentará cargar desde CSV sin borrar el archivo binario.";
                cargarDesdeCsvSeguro();
                return aviso;
            }
        }

        cargarDesdeCsvSeguro();
        return "Binario no encontrado. Catálogo cargado desde CSV (" + archivoCsv + "). Total: "
                + biblioteca.getMateriales().size();
    }

    private void cargarDesdeCsvSeguro() {
        try {
            List<MaterialBiblioteca> desdeCsv = repositorioFallbackCsv.cargar();
            biblioteca.establecerMateriales(desdeCsv);
        } catch (IOException e) {
            System.out.println("Aviso al cargar CSV: " + e.getMessage());
        }
    }

    public void guardar() throws IOException {
        repositorioPrincipal.guardar(biblioteca.getMateriales());
    }

    public void exportarCsv() throws IOException {
        repositorioFallbackCsv.guardar(biblioteca.getMateriales());
    }

    public Path generarReporte() throws IOException {
        Path directorioPadre = archivoReporte.getParent();
        if (directorioPadre != null && Files.notExists(directorioPadre)) {
            Files.createDirectories(directorioPadre);
        }

        Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());
        List<MaterialBiblioteca> materiales = biblioteca.getMateriales();
        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        StringBuilder contenido = new StringBuilder();
        contenido.append("REPORTE DE BIBlLIOTECA ").append(System.lineSeparator());
        contenido.append("Fecha y hora de generación: ").append(fechaHora).append(System.lineSeparator());
        contenido.append("Total de materiales: ").append(materiales.size()).append(System.lineSeparator());
        contenido.append("Total de páginas: ").append(reportes.totalPaginas()).append(System.lineSeparator());
        contenido.append("Top de autores: ").append(reportes.topAutores(5)).append(System.lineSeparator());
        contenido.append("Resumen de disponibilidad: ").append(reportes.resumenDisponibilidad()).append(System.lineSeparator());
        contenido.append(System.lineSeparator());
        contenido.append("CATÁLOGO (Código | Título | Tipo)").append(System.lineSeparator());

        for (MaterialBiblioteca m : materiales) {
            contenido.append(m.getCodigo())
                    .append(" | ")
                    .append(m.getTitulo())
                    .append(" | ")
                    .append(m.tipo())
                    .append(System.lineSeparator());
        }

        Path temporal = Files.createTempFile(
                directorioPadre != null ? directorioPadre : Path.of("."),
                "reporte-",
                ".txt.tmp"
        );
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                writer.write(contenido.toString());
            }
            try {
                Files.move(temporal, archivoReporte, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ex) {
                Files.move(temporal, archivoReporte, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            Files.deleteIfExists(temporal);
            throw e;
        }
        return archivoReporte;
    }
}


