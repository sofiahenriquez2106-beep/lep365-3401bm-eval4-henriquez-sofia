package com.example.biblioteca;

import java.io.Serializable;

public interface Prestable extends Serializable {
    boolean prestar();
    boolean devolver();
    boolean estaDisponible();
}