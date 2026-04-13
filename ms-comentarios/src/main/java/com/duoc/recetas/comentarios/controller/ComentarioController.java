package com.duoc.recetas.comentarios.controller;

import com.duoc.recetas.comentarios.dto.ComentarioRequest;
import com.duoc.recetas.comentarios.dto.ComentarioResponse;
import com.duoc.recetas.comentarios.dto.ResumenValoracion;
import com.duoc.recetas.comentarios.service.ComentarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Controlador REST – Microservicio ms-comentarios (puerto 8085).
 *
 * Endpoints PÚBLICOS (sin JWT):
 *   GET /api/comentarios/receta/{recetaId}           → lista comentarios
 *   GET /api/comentarios/receta/{recetaId}/resumen   → promedio + total
 *
 * Endpoints PRIVADOS (requieren JWT):
 *   POST   /api/comentarios/receta/{recetaId}  → crear comentario     [S5]
 *   PUT    /api/comentarios/{id}               → editar comentario     [S5]
 *   DELETE /api/comentarios/{id}               → eliminar comentario   [S5]
 *
 * OWASP A04 – El autor se extrae del token (Authentication), nunca del body.
 */
@RestController
@RequestMapping("/api/comentarios")
public class ComentarioController {

    @Autowired
    private ComentarioService comentarioService;

    // ── PÚBLICOS ──────────────────────────────────────────────────────────────

    /**
     * GET /api/comentarios/receta/{recetaId}
     * Lista todos los comentarios activos de una receta.
     */
    @GetMapping("/receta/{recetaId}")
    public ResponseEntity<List<ComentarioResponse>> listar(@PathVariable Long recetaId) {
        return ResponseEntity.ok(comentarioService.listarPorReceta(recetaId));
    }

    /**
     * GET /api/comentarios/receta/{recetaId}/resumen
     * Retorna promedio de estrellas y total de comentarios.
     * Usado por el frontend para mostrar las estrellas en la tarjeta de receta.
     */
    @GetMapping("/receta/{recetaId}/resumen")
    public ResponseEntity<ResumenValoracion> resumen(@PathVariable Long recetaId) {
        return ResponseEntity.ok(comentarioService.resumenValoracion(recetaId));
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "ms-comentarios"));
    }

    // ── PRIVADOS ──────────────────────────────────────────────────────────────

    /**
     * POST /api/comentarios/receta/{recetaId}
     * Crea un comentario. El autor se extrae del JWT (Authentication).
     * Body: { "texto": "...", "valoracion": 4 }
     */
    @PostMapping("/receta/{recetaId}")
    public ResponseEntity<?> crear(@PathVariable Long recetaId,
                                   @Valid @RequestBody ComentarioRequest dto,
                                   Authentication auth) {
        // El username viene del token, no del body (OWASP A04)
        String username = auth.getName();
        ComentarioResponse creado = comentarioService.crear(recetaId, dto, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    /**
     * PUT /api/comentarios/{id}
     * Edita un comentario. Solo el autor o ADMIN pueden hacerlo.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable Long id,
                                    @Valid @RequestBody ComentarioRequest dto,
                                    Authentication auth) {
        try {
            String username = auth.getName();
            // Extraer rol del token (authority tiene prefijo ROLE_)
            String role = auth.getAuthorities().stream()
                    .findFirst()
                    .map(a -> a.getAuthority().replace("ROLE_", ""))
                    .orElse("USER");

            ComentarioResponse editado = comentarioService.editar(id, dto, username, role);
            return ResponseEntity.ok(editado);

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            // El usuario no es el autor ni ADMIN (OWASP A01)
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/comentarios/{id}
     * Soft-delete. Solo el autor o ADMIN pueden eliminar.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id, Authentication auth) {
        try {
            String username = auth.getName();
            String role = auth.getAuthorities().stream()
                    .findFirst()
                    .map(a -> a.getAuthority().replace("ROLE_", ""))
                    .orElse("USER");

            comentarioService.eliminar(id, username, role);
            return ResponseEntity.ok(Map.of("mensaje", "Comentario eliminado correctamente"));

        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
