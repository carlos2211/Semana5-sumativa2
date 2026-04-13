package com.duoc.recetas.recetas.service;

import com.duoc.recetas.recetas.dto.RecetaRequest;
import com.duoc.recetas.recetas.model.Receta;
import com.duoc.recetas.recetas.repository.RecetaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;


@Service
public class RecetaService {

    @Autowired
    private RecetaRepository recetaRepo;

    

    /** Recetas para el home: recientes + populares. */
    public List<Receta> getRecientes() {
        return recetaRepo.findTop4ByActivoTrueOrderByIdDesc();
    }

    public List<Receta> getPopulares() {
        return recetaRepo.findByPopularTrueAndActivoTrue();
    }

    /** Búsqueda pública por texto en nombre, tipo, país o dificultad. */
    public List<Receta> buscar(String q) {
        if (q == null || q.isBlank()) {
            return recetaRepo.findByActivoTrue();
        }
        // Sanitizar (OWASP A03): limitar longitud y eliminar caracteres peligrosos
        String termino = q.trim()
                          .replaceAll("[<>\"'%;()&+]", "")
                          .substring(0, Math.min(q.trim().length(), 100));

        return recetaRepo
            .findByActivoTrueAndNombreContainingIgnoreCaseOrActivoTrueAndTipoCocinaContainingIgnoreCaseOrActivoTrueAndPaisOrigenContainingIgnoreCaseOrActivoTrueAndDificultadContainingIgnoreCase(
                termino, termino, termino, termino);
    }

    

    public List<Receta> getTodas() {
        return recetaRepo.findByActivoTrue();
    }

    public Receta getPorId(Long id) {
        validarId(id);
        return recetaRepo.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new NoSuchElementException("Receta no encontrada: " + id));
    }

   

    @Transactional
    public Receta crear(RecetaRequest dto, String username) {
        Receta r = new Receta();
        mapearDtoAEntidad(dto, r);
        r.setCreadoPor(username);
        return recetaRepo.save(r);
    }

    @Transactional
    public Receta actualizar(Long id, RecetaRequest dto, String username) {
        validarId(id);
        Receta r = getPorId(id);
        mapearDtoAEntidad(dto, r);
        return recetaRepo.save(r);
    }

    /**
     * Soft-delete: marca activo=false en lugar de DELETE físico.
     * Preserva integridad referencial con MediaFiles y Comentarios.
     */
    @Transactional
    public void eliminar(Long id) {
        validarId(id);
        Receta r = getPorId(id);
        r.setActivo(false);
        recetaRepo.save(r);
    }

    

    private void mapearDtoAEntidad(RecetaRequest dto, Receta r) {
        r.setNombre(sanitize(dto.getNombre()));
        r.setTipoCocina(sanitize(dto.getTipoCocina()));
        r.setPaisOrigen(sanitize(dto.getPaisOrigen()));
        r.setDificultad(dto.getDificultad());
        r.setTiempoCoccion(dto.getTiempoCoccion());
        r.setDescripcion(sanitize(dto.getDescripcion()));
        r.setImagen(dto.getImagen());
        r.setPopular(dto.isPopular());
    }

    /** Valida que el ID sea positivo (OWASP A01 – previene IDOR con IDs negativos). */
    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de receta inválido: " + id);
        }
    }

    /** Elimina caracteres XSS/Injection de strings de texto libre (OWASP A03). */
    private String sanitize(String input) {
        if (input == null) return null;
        return input.trim().replaceAll("[<>\"']", "");
    }
}
