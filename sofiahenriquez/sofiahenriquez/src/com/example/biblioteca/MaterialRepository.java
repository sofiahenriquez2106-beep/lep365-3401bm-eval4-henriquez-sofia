package com.example.biblioteca;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaterialRepository extends JpaRepository<MaterialBiblioteca, String> {

    Optional<MaterialBiblioteca> findByCodigo(String codigo);
}