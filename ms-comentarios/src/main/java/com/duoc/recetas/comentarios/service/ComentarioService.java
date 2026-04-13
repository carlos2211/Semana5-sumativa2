package com.duoc.recetas.comentarios.service;

import com.duoc.recetas.comentarios.dto.ComentarioRequest;
import com.duoc.recetas.comentarios.dto.ComentarioResponse;
import com.duoc.recetas.comentarios.dto.ResumenValoracion;
import com.duoc.recetas.comentarios.model.Comentario;
import com.duoc.recetas.comentarios.repository.ComentarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para Comentarios y Valoraciones.
 *
 * Seguridad aplicada:
 *  OWASP A01 – Broken Access Control:
 *    Solo el autor original o un ADMIN puede eliminar un comentario.
 *    Se valida en {@link #eliminar(Long, String, String)}.
 *  OWASP A03 – Injection:
 *    El texto del comentario se sanea antes de persistir.
 *  OWASP A04 – Insecure Design:
 *    El 'autor' se extrae del JWT (Principal), nunca del body del request.
 *    Así no se puede suplantar a otro usuario al comentar.
 */
@Service
public class ComentarioService {

    @Autowired
    private ComentarioRepository repo;

    // ── LECTURA PÚBLICA ───────────────────────────────────────────────────────

    /**
     * Lista los comentarios activos de una receta, del más reciente al más antiguo.
     */
    public List<ComentarioResponse> listarPorReceta(Long recetaId) {
        return repo.findByRecetaIdAndActivoTrueOrderByFechaComentarioDesc(recetaId)
                   .stream()
                   .map(ComentarioResponse::from)
                   .collect(Collectors.toList());
    }

    /**
     * Retorna el promedio de valoración y cantidad de comentarios de una receta.
     * Usado por el frontend para mostrar las estrellas en la tarjeta.
     */
    public ResumenValoracion resumenValoracion(Long recetaId) {
        double promedio = repo.calcularPromedio(recetaId).orElse(0.0);
        // Redondear a 1 decimal (ej: 4.2 estrellas)
        promedio = Math.round(promedio * 10.0) / 10.0;
        long total = repo.contarPorReceta(recetaId);
        return new ResumenValoracion(recetaId, promedio, total);
    }

    // ── ESCRITURA PRIVADA ─────────────────────────────────────────────────────

    /**
     * Crea un nuevo comentario.
     *
     * @param recetaId  ID de la receta comentada
     * @param dto       Texto y valoración del comentario
     * @param username  Autor, extraído del JWT (nunca del body)
     */
    @Transactional
    public ComentarioResponse crear(Long recetaId, ComentarioRequest dto, String username) {
        Comentario c = new Comentario();
        c.setRecetaId(recetaId);
        c.setTexto(sanitize(dto.getTexto()));
        c.setValoracion(dto.getValoracion());
        // OWASP A04: el autor viene del token, no del body del request
        c.setAutor(username);
        return ComentarioResponse.from(repo.save(c));
    }

    /**
     * Edita el texto y/o valoración de un comentario existente.
     * Solo el autor original puede editar (OWASP A01).
     */
    @Transactional
    public ComentarioResponse editar(Long id, ComentarioRequest dto,
                                     String username, String role) {
        Comentario c = obtenerActivo(id);
        validarPropietario(c, username, role);

        c.setTexto(sanitize(dto.getTexto()));
        c.setValoracion(dto.getValoracion());
        return ComentarioResponse.from(repo.save(c));
    }

    /**
     * Soft-delete de un comentario.
     * Solo el autor o un ADMIN pueden eliminarlo (OWASP A01).
     */
    @Transactional
    public void eliminar(Long id, String username, String role) {
        Comentario c = obtenerActivo(id);
        validarPropietario(c, username, role);
        c.setActivo(false);
        repo.save(c);
    }

    // ── AUXILIARES ────────────────────────────────────────────────────────────

    private Comentario obtenerActivo(Long id) {
        return repo.findByIdAndActivoTrue(id)
                   .orElseThrow(() -> new NoSuchElementException("Comentario no encontrado: " + id));
    }

    /**
     * Valida que el usuario sea el autor del comentario o tenga rol ADMIN.
     * OWASP A01 – Broken Access Control: previene que un usuario borre comentarios ajenos.
     */
    private void validarPropietario(Comentario c, String username, String role) {
        boolean esAutor = c.getAutor().equals(username);
        boolean esAdmin = "ADMIN".equalsIgnoreCase(role);
        if (!esAutor && !esAdmin) {
            throw new SecurityException("No tienes permiso para modificar este comentario");
        }
    }

    /**
     * Elimina caracteres HTML/JS peligrosos del texto (OWASP A03 – XSS).
     * No se usa encode HTML aquí porque el frontend ya lo maneja con React,
     * pero igualmente se sanea en backend como defensa en profundidad.
     */
    private String sanitize(String input) {
        if (input == null) return "";
        return input.trim()
                    .replaceAll("<", "&lt;")
                    .replaceAll(">", "&gt;")
                    .replaceAll("\"", "&quot;")
                    .replaceAll("'", "&#x27;");
    }
}
