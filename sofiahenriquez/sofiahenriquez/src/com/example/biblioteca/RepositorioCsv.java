package com.example.biblioteca;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class RepositorioCsv implements Repositorio {

    private static final String ENCABEZADO_ESPERADO =
            "codigo,tipo,titulo,anio,paginas,autor,numero,periodicidad,disponible";
    private static final int CANTIDAD_CAMPOS = 9;

    private final Path archivoCsv;

    public RepositorioCsv(Path archivoCsv) {
        this.archivoCsv = archivoCsv;
    }

    @Override
    public List<MaterialBiblioteca> cargar() throws IOException {
        if (Files.notExists(archivoCsv)) {
            throw new IOException("No existe el archivo CSV: " + archivoCsv);
        }
        if (Files.size(archivoCsv) == 0) {
            throw new IOException("El archivo CSV está vacío: " + archivoCsv);
        }

        List<MaterialBiblioteca> resultado = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(archivoCsv, StandardCharsets.UTF_8)) {
            List<String> primeraFila = leerRegistroCsv(reader);
            if (primeraFila == null || primeraFila.isEmpty()) {
                throw new IOException("El archivo CSV no tiene encabezado válido.");
            }
            String encabezadoLeido = String.join(",", primeraFila).trim();
            if (!encabezadoLeido.equalsIgnoreCase(ENCABEZADO_ESPERADO)) {
                throw new IOException("Encabezado CSV inválido. Se esperaba: " + ENCABEZADO_ESPERADO);
            }

            List<String> campos;
            int numeroRegistro = 1;
            while ((campos = leerRegistroCsv(reader)) != null) {
                numeroRegistro++;
                if (campos.size() == 1 && campos.get(0).isBlank()) {
                    continue;
                }
                if (campos.size() != CANTIDAD_CAMPOS) {
                    throw new IOException("Cantidad de campos inválida en registro " + numeroRegistro
                            + ": se esperaban " + CANTIDAD_CAMPOS + " y llegaron " + campos.size());
                }
                resultado.add(parsearMaterial(campos, numeroRegistro));
            }
        }
        return resultado;
    }

    @Override
    public void guardar(List<MaterialBiblioteca> materiales) throws IOException {
        Path directorioPadre = archivoCsv.getParent();
        if (directorioPadre != null && Files.notExists(directorioPadre)) {
            Files.createDirectories(directorioPadre);
        }

        Path archivoTemporal = Files.createTempFile(
                directorioPadre != null ? directorioPadre : Path.of("."),
                "biblioteca-",
                ".csv.tmp"
        );

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(archivoTemporal, StandardCharsets.UTF_8)) {
                writer.write(ENCABEZADO_ESPERADO);
                writer.newLine();

                for (MaterialBiblioteca m : materiales) {
                    List<String> fila = serializarMaterial(m);
                    writer.write(formatearLineaCsv(fila));
                    writer.newLine();
                }
            }
            moverAtomicamente(archivoTemporal, archivoCsv);
        } catch (IOException e) {
            Files.deleteIfExists(archivoTemporal);
            throw e;
        }
    }

    private MaterialBiblioteca parsearMaterial(List<String> campos, int fila) throws IOException {
        String codigo = campos.get(0).trim();
        String tipo = campos.get(1).trim();
        String titulo = campos.get(2);
        String anioStr = campos.get(3).trim();
        String paginasStr = campos.get(4).trim();
        String autor = campos.get(5).trim();
        String numeroStr = campos.get(6).trim();
        String periodicidad = campos.get(7).trim();
        String disponibleStr = campos.get(8).trim();

        if (codigo.isEmpty() || tipo.isEmpty() || titulo.isBlank()) {
            throw new IOException("Campos obligatorios vacíos en registro " + fila);
        }

        int anio;
        int paginas;
        try {
            anio = Integer.parseInt(anioStr);
            paginas = Integer.parseInt(paginasStr);
        } catch (NumberFormatException e) {
            throw new IOException("Año o páginas inválidos en registro " + fila, e);
        }

        if ("Libro".equalsIgnoreCase(tipo)) {
            boolean disponible = parsearBooleanoEstricto(disponibleStr, fila);
            return new Libro(codigo, titulo, anio, paginas, autor, disponible);
        } else if ("Revista".equalsIgnoreCase(tipo)) {
            int numero = 0;
            if (!numeroStr.isEmpty()) {
                try {
                    numero = Integer.parseInt(numeroStr);
                } catch (NumberFormatException e) {
                    throw new IOException("Número de revista inválido en registro " + fila, e);
                }
            }
            return new Revista(codigo, titulo, anio, paginas, numero, periodicidad);
        } else {
            throw new IOException("Tipo de material desconocido '" + tipo + "' en registro " + fila);
        }
    }

    private boolean parsearBooleanoEstricto(String valor, int fila) throws IOException {
        if ("true".equalsIgnoreCase(valor)) {
            return true;
        }
        if ("false".equalsIgnoreCase(valor)) {
            return false;
        }
        throw new IOException("Valor booleano inválido ('" + valor + "') en registro " + fila);
    }

    private List<String> serializarMaterial(MaterialBiblioteca m) {
        if (m instanceof Libro libro) {
            return List.of(
                    libro.getCodigo(),
                    "Libro",
                    libro.getTitulo(),
                    String.valueOf(libro.getAnioPublicacion()),
                    String.valueOf(libro.getPaginas()),
                    libro.getAutor(),
                    "",
                    "",
                    String.valueOf(libro.estaDisponible())
            );
        }
        if (m instanceof Revista revista) {
            return List.of(
                    revista.getCodigo(),
                    "Revista",
                    revista.getTitulo(),
                    String.valueOf(revista.getAnioPublicacion()),
                    String.valueOf(revista.getPaginas()),
                    "",
                    String.valueOf(revista.getNumero()),
                    revista.getPeriodicidad(),
                    ""
            );
        }
        return List.of(
                m.getCodigo(),
                m.tipo(),
                m.getTitulo(),
                String.valueOf(m.getAnioPublicacion()),
                String.valueOf(m.getPaginas()),
                "",
                "",
                "",
                ""
        );
    }

    private String formatearLineaCsv(List<String> campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escaparCampoCsv(campos.get(i)));
        }
        return sb.toString();
    }

    private String escaparCampoCsv(String valor) {
        String seguro = valor == null ? "" : valor;
        boolean requiereComillas = seguro.indexOf(',') >= 0
                || seguro.indexOf(';') >= 0
                || seguro.indexOf('"') >= 0
                || seguro.indexOf('\n') >= 0
                || seguro.indexOf('\r') >= 0;
        if (!requiereComillas) {
            return seguro;
        }
        return "\"" + seguro.replace("\"", "\"\"") + "\"";
    }

    private List<String> leerRegistroCsv(BufferedReader reader) throws IOException {
        List<String> campos = new ArrayList<>();
        StringBuilder campoActual = new StringBuilder();
        boolean entreComillas = false;
        boolean hayContenido = false;

        while (true) {
            int c = reader.read();
            if (c == -1) {
                if (!hayContenido && campoActual.length() == 0 && campos.isEmpty()) {
                    return null;
                }
                if (entreComillas) {
                    throw new IOException("Comillas sin cerrar en el archivo CSV.");
                }
                campos.add(campoActual.toString());
                return campos;
            }

            hayContenido = true;
            char ch = (char) c;

            if (entreComillas) {
                if (ch == '"') {
                    reader.mark(2);
                    int siguiente = reader.read();
                    if (siguiente == '"') {
                        campoActual.append('"');
                    } else {
                        reader.reset();
                        entreComillas = false;
                    }
                } else {
                    campoActual.append(ch);
                }
            } else {
                if (ch == '"') {
                    entreComillas = true;
                } else if (ch == ',') {
                    campos.add(campoActual.toString());
                    campoActual.setLength(0);
                } else if (ch == '\n') {
                    campos.add(campoActual.toString());
                    return campos;
                } else if (ch == '\r') {
                    reader.mark(2);
                    int siguiente = reader.read();
                    if (siguiente != '\n') {
                        reader.reset();
                    }
                    campos.add(campoActual.toString());
                    return campos;
                } else {
                    campoActual.append(ch);
                }
            }
        }
    }

    private void moverAtomicamente(Path origen, Path destino) throws IOException {
        try {
            Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicEx) {
            Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
