package com.example.biblioteca;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BibliotecaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApplication.class, args);
    }

    @Bean
    CommandLineRunner cargarDatosIniciales(MaterialRepository materialRepository) {
        return args -> {
            if (materialRepository.count() == 0) {
                Libro libro1 = new Libro();
                libro1.setCodigo("LIB001");
                libro1.setTitulo("Cien años de soledad");
                libro1.setDisponible(true);

                Revista revista1 = new Revista();
                revista1.setCodigo("REV001");
                revista1.setTitulo("National Geographic");
                revista1.setDisponible(true);

                materialRepository.save(libro1);
                materialRepository.save(revista1);
            }
        };
    }
}
