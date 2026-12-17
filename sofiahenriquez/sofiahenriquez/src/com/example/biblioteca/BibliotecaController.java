package com.example.biblioteca;

import com.example.biblioteca.dto.MaterialRequest;
import com.example.biblioteca.dto.MaterialResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BibliotecaController {

    private final GestionBibliotecaService service;

    public BibliotecaController(GestionBibliotecaService service) {
        this.service = service;
    }

    @GetMapping("/materiales")
    public List<MaterialResponse> listarMateriales(
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) Boolean danado,
            @RequestParam(required = false) String q
    ) {
        return service.listarMateriales(disponible, danado, q);
    }

    @GetMapping("/materiales/{codigo}")
    public MaterialResponse obtenerMaterial(@PathVariable String codigo) {
        return service.obtenerPorCodigo(codigo);
    }

    @PostMapping("/materiales")
    public ResponseEntity<MaterialResponse> crearMaterial(@Valid @RequestBody MaterialRequest request) {
        MaterialResponse creado = service.crearMaterial(request);
        URI location = URI.create("/api/materiales/" + creado.codigo());
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/materiales/{codigo}")
    public MaterialResponse actualizarMaterial(
            @PathVariable String codigo,
            @Valid @RequestBody MaterialRequest request
    ) {
        return service.actualizarMaterial(codigo, request);
    }

    @DeleteMapping("/materiales/{codigo}")
    public ResponseEntity<Void> eliminarMaterial(@PathVariable String codigo) {
        service.eliminarMaterial(codigo);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/prestamos")
    public PrestamoEntidad prestar(
            @RequestParam String codigo,
            @RequestParam String usuario
    ) {
        return service.registrarPrestamo(
                 codigo.trim(),usuario.trim());
    }

    @PostMapping("/prestamos/devolver/{codigo}")
    public PrestamoEntidad devolver(@PathVariable String codigo) {
        return service.devolverMaterial(codigo);
    }

    @GetMapping("/prestamos/historial/{codigo}")
    public List<PrestamoEntidad> historial(@PathVariable String codigo) {
        return service.obtenerHistorial(codigo);
    }
}
