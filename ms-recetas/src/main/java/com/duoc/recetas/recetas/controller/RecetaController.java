package com.duoc.recetas.recetas.controller;

import com.duoc.recetas.recetas.dto.RecetaRequest;
import com.duoc.recetas.recetas.model.Receta;
import com.duoc.recetas.recetas.service.RecetaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;


@RestController
@RequestMapping("/api/recetas")
public class RecetaController {

    @Autowired
    private RecetaService recetaService;

   

    /**
     * GET /api/recetas/publicas
     * Retorna recientes y populares para la página home.
     * No requiere autenticación.
     */
    @GetMapping("/publicas")
    public ResponseEntity<?> getPublicas() {
        return ResponseEntity.ok(Map.of(
            "recientes", recetaService.getRecientes(),
            "populares", recetaService.getPopulares()
        ));
    }

    @GetMapping("/populares")
    public ResponseEntity<List<Receta>> getPopulares() {
        return ResponseEntity.ok(recetaService.getPopulares());
    }

    @GetMapping("/recientes")
    public ResponseEntity<List<Receta>> getRecientes() {
        return ResponseEntity.ok(recetaService.getRecientes());
    }

    /**
     * GET /api/recetas/buscar?q=carbonara
     * Búsqueda por texto en nombre, tipo de cocina, país o dificultad.
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<Receta>> buscar(
            @RequestParam(required = false, defaultValue = "") String q) {
        return ResponseEntity.ok(recetaService.buscar(q));
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "ms-recetas"));
    }

    

    /**
     * GET /api/recetas
     * Requiere JWT. Retorna todas las recetas activas.
     */
    @GetMapping
    public ResponseEntity<List<Receta>> getTodas() {
        return ResponseEntity.ok(recetaService.getTodas());
    }

    /**
     * GET /api/recetas/{id}
     * Requiere JWT. Detalle de una receta.
     * OWASP A01: valida que el ID sea positivo (ver RecetaService).
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(recetaService.getPorId(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /api/recetas
     * Requiere JWT. Crea una nueva receta.
     * El username se extrae del token (Principal), no del body.
     */
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody RecetaRequest dto,
                                   Principal principal) {
        Receta creada = recetaService.crear(dto, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /**
     * PUT /api/recetas/{id}
     * Requiere JWT. Actualiza una receta existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id,
                                        @Valid @RequestBody RecetaRequest dto,
                                        Principal principal) {
        try {
            Receta actualizada = recetaService.actualizar(id, dto, principal.getName());
            return ResponseEntity.ok(actualizada);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/recetas/{id}
     * Requiere JWT. Soft-delete (activo = false), no borra físicamente.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            recetaService.eliminar(id);
            return ResponseEntity.ok(Map.of("mensaje", "Receta eliminada correctamente"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
