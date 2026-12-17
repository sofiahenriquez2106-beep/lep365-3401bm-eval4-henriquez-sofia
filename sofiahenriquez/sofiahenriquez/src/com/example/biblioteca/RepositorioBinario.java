package com.example.biblioteca;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class RepositorioBinario implements Repositorio {

    private final Path archivoBinario;

    public RepositorioBinario(Path archivoBinario) {
        this.archivoBinario = archivoBinario;
    }

    @Override
    public List<MaterialBiblioteca> cargar() throws IOException {
        if (Files.notExists(archivoBinario)) {
            throw new IOException("No existe el archivo binario: " + archivoBinario);
        }
        if (Files.size(archivoBinario) == 0) {
            throw new IOException("El archivo binario está vacío: " + archivoBinario);
        }

        try (InputStream in = Files.newInputStream(archivoBinario);
             ObjectInputStream ois = new ObjectInputStream(in)) {

            Object obj = ois.readObject();
            if (!(obj instanceof List<?> listaRaw)) {
                throw new IOException("El archivo binario no contiene una lista válida de materiales.");
            }

            List<MaterialBiblioteca> cargados = new ArrayList<>();
            for (Object elemento : listaRaw) {
                if (!(elemento instanceof MaterialBiblioteca material)) {
                    throw new IOException("El archivo binario contiene un elemento corrupto o incompatible.");
                }
                cargados.add(material);
            }
            return cargados;
        } catch (EOFException e) {
            throw new IOException("El archivo binario está truncado o incompleto.", e);
        } catch (ClassNotFoundException e) {
            throw new IOException("El archivo binario está corrupto o pertenece a otra versión de clases.", e);
        } catch (IOException e) {
            throw new IOException("No se pudo leer el archivo binario (posiblemente está corrupto): " + e.getMessage(), e);
        }
    }

    @Override
    public void guardar(List<MaterialBiblioteca> materiales) throws IOException {
        Path directorioPadre = archivoBinario.getParent();
        if (directorioPadre != null && Files.notExists(directorioPadre)) {
            Files.createDirectories(directorioPadre);
        }

        Path archivoTemporal = Files.createTempFile(
                directorioPadre != null ? directorioPadre : Path.of("."),
                "biblioteca-",
                ".bin.tmp"
        );

        try {
            try (OutputStream out = Files.newOutputStream(archivoTemporal);
                 ObjectOutputStream oos = new ObjectOutputStream(out)) {
                oos.writeObject(new ArrayList<>(materiales));
                oos.flush();
            }
            moverAtomicamente(archivoTemporal, archivoBinario);
        } catch (IOException e) {
            Files.deleteIfExists(archivoTemporal);
            throw e;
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


