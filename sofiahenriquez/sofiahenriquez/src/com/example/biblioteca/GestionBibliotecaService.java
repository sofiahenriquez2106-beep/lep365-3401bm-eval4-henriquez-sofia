package com.example.biblioteca;

import com.example.biblioteca.dto.MaterialRequest;
import com.example.biblioteca.dto.MaterialResponse;
import com.example.biblioteca.error.ConflictoException;
import com.example.biblioteca.error.NoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class GestionBibliotecaService {

    private final MaterialRepository materialRepository;
    private final PrestamoRepository prestamoRepository;

    public GestionBibliotecaService(MaterialRepository materialRepository, PrestamoRepository prestamoRepository) {
        this.materialRepository = materialRepository;
        this.prestamoRepository = prestamoRepository;
    }

    public List<MaterialResponse> listarMateriales(Boolean disponible, Boolean danado, String q) {
        return materialRepository.findAll().stream()
                .filter(m -> disponible == null || m.isDisponible() == disponible)
                .filter(m -> danado == null || m.isDanado() == danado)
                .filter(m -> q == null || q.isBlank()
                        || m.getTitulo().toLowerCase().contains(q.toLowerCase())
                        || m.getCodigo().toLowerCase().contains(q.toLowerCase()))
                .map(this::toResponse)
                .toList();
    }

    public MaterialResponse obtenerPorCodigo(String codigo) {
        MaterialBiblioteca material = materialRepository.findById(codigo)
                .orElseThrow(() -> new NoEncontradoException("Material no encontrado: " + codigo));
        return toResponse(material);
    }

    @Transactional
    public MaterialResponse crearMaterial(MaterialRequest req) {
        if (materialRepository.existsById(req.codigo())) {
            throw new ConflictoException("Ya existe un material con el código: " + req.codigo());
        }

        MaterialBiblioteca material;
        if ("REVISTA".equalsIgnoreCase(req.tipo())) {
            Revista revista = new Revista();
            revista.setNumero(req.numero() != null ? req.numero() : 0);
            revista.setPeriodicidad(req.periodicidad());
            material = revista;
        } else if ("LIBRO".equalsIgnoreCase(req.tipo())) {
            Libro libro = new Libro();
            libro.setAutor(req.autor());
            material = libro;
        } else {
            throw new ConflictoException("Tipo de material inválido (use LIBRO o REVISTA): " + req.tipo());
        }

        material.setCodigo(req.codigo());
        material.setTitulo(req.titulo());
        material.setAnioPublicacion(req.anioPublicacion());
        material.setPaginas(req.paginas());
        material.setDisponible(req.disponible() != null ? req.disponible() : true);
        material.setDanado(req.danado() != null ? req.danado() : false);

        return toResponse(materialRepository.save(material));
    }

    @Transactional
    public MaterialResponse actualizarMaterial(String codigo, MaterialRequest req) {
        MaterialBiblioteca material = materialRepository.findById(codigo)
                .orElseThrow(() -> new NoEncontradoException("Material no encontrado: " + codigo));

        material.setTitulo(req.titulo());
        material.setAnioPublicacion(req.anioPublicacion());
        material.setPaginas(req.paginas());
        if (req.disponible() != null) {
            material.setDisponible(req.disponible());
        }
        if (req.danado() != null) {
            material.setDanado(req.danado());
        }

        if (material instanceof Libro libro) {
            libro.setAutor(req.autor());
        } else if (material instanceof Revista revista) {
            if (req.numero() != null) {
                revista.setNumero(req.numero());
            }
            revista.setPeriodicidad(req.periodicidad());
        }

        return toResponse(materialRepository.save(material));
    }

    @Transactional
    public void eliminarMaterial(String codigo) {
        MaterialBiblioteca material = materialRepository.findById(codigo)
                .orElseThrow(() -> new NoEncontradoException("Material no encontrado: " + codigo));

        boolean tienePrestamoActivo = prestamoRepository
                .findFirstByMaterialCodigoAndFechaDevolucionIsNull(codigo)
                .isPresent();

        if (tienePrestamoActivo) {
            throw new ConflictoException("No se puede eliminar un material con préstamo activo: " + codigo);
        }

        materialRepository.delete(material);
    }

    @Transactional
    public PrestamoEntidad registrarPrestamo(String codigo, String usuario) {
        MaterialBiblioteca material = materialRepository.findById(codigo)
                .orElseThrow(() -> new NoEncontradoException("Material no encontrado: " + codigo));

        if (!material.isDisponible() || material.isDanado()) {
            throw new ConflictoException("El material no está disponible para préstamo o está dañado: " + codigo);
        }

        material.setDisponible(false);
        materialRepository.save(material);

        PrestamoEntidad prestamo = new PrestamoEntidad(material, usuario, LocalDate.now());
        return prestamoRepository.save(prestamo);
    }

    @Transactional
    public PrestamoEntidad devolverMaterial(String codigo) {
        MaterialBiblioteca material = materialRepository.findById(codigo)
                .orElseThrow(() -> new NoEncontradoException("Material no encontrado: " + codigo));

        PrestamoEntidad prestamo = prestamoRepository
                .findFirstByMaterialCodigoAndFechaDevolucionIsNull(codigo)
                .orElseThrow(() -> new ConflictoException("El material no tiene un préstamo activo: " + codigo));

        prestamo.setFechaDevolucion(LocalDate.now());
        material.setDisponible(true);
        materialRepository.save(material);

        return prestamoRepository.save(prestamo);
    }

    public List<PrestamoEntidad> obtenerHistorial(String codigo) {
        if (!materialRepository.existsById(codigo)) {
            throw new NoEncontradoException("Material no encontrado: " + codigo);
        }
        return prestamoRepository.findByMaterialCodigoOrderByFechaDesc(codigo);
    }


    private MaterialResponse toResponse(MaterialBiblioteca m) {
        String tipo = (m instanceof Revista) ? "REVISTA" : "LIBRO";
        String autor = (m instanceof Libro l) ? l.getAutor() : null;
        Integer numero = (m instanceof Revista r) ? r.getNumero() : null;
        String periodicidad = (m instanceof Revista r) ? r.getPeriodicidad() : null;

        return new MaterialResponse(
                m.getCodigo(),
                m.getTitulo(),
                tipo,
                m.getAnioPublicacion(),
                m.getPaginas(),
                m.isDisponible(),
                m.isDanado(),
                autor,
                numero,
                periodicidad
        );
    }
}

