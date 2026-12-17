package com.example.biblioteca;

import java.io.IOException;
import java.util.List;

public interface Repositorio {
    List<MaterialBiblioteca> cargar() throws IOException;
    void guardar(List<MaterialBiblioteca> materiales) throws IOException;
}
