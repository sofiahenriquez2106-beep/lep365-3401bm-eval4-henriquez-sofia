package com.example.biblioteca;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BibliotecaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deberiaCrearConsultarPrestarDevolverYEliminarMaterial() throws Exception {
        Map<String, Object> nuevoLibro = Map.of(
                "codigo", "LIB-901",
                "titulo", "Clean Code",
                "tipo", "LIBRO",
                "anioPublicacion", 2008,
                "paginas", 464,
                "disponible", true,
                "danado", false,
                "autor", "Robert C. Martin"
        );

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoLibro)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.codigo").value("LIB-901"))
                .andExpect(jsonPath("$.disponible").value(true));

        mockMvc.perform(get("/api/materiales/LIB-901"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));

        mockMvc.perform(post("/api/prestamos")
                        .param("codigo", "LIB-901")
                        .param("usuario", "Ana Pérez"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/prestamos")
                        .param("codigo", "LIB-901")
                        .param("usuario", "Luis Gómez"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/materiales/LIB-901"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/prestamos/devolver/LIB-901"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/materiales/LIB-901"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/materiales/LIB-901"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deberiaRechazarSolicitudInvalidaConBadRequest() throws Exception {
        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}

