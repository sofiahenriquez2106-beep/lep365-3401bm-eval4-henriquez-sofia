package com.example.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired ;
import org.springframework.boot.test. autoconfigure.orm.jpa. DataJpaTest;

import static org.junit.jupiter.api. Assertions.assertTrue;

@DataJpaTest
class MaterialRepositoryTest {

@Autowired
MaterialRepository repo;

@Test
void guardaYBuscaPorCodigo() {
    repo.save(new Libro("LIB-001", "Cien años de soledad",
            1967, 471, "Gabriel García Márquez", true));

    assertTrue(repo.findById("LIB-001").isPresent());
}
}

