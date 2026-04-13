package com.duoc.recetas.social.controller;

import com.duoc.recetas.social.dto.CompartirRequest;
import com.duoc.recetas.social.dto.CompartirResponse;
import com.duoc.recetas.social.dto.LinksCompartir;
import com.duoc.recetas.social.service.SocialService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/social")
public class SocialController {

    @Autowired
    private SocialService socialService;

 
    @GetMapping("/links/{recetaId}")
    public ResponseEntity<LinksCompartir> getLinks(
            @PathVariable Long recetaId,
            @RequestParam(defaultValue = "Receta") String nombre) {
        return ResponseEntity.ok(socialService.generarLinks(recetaId, nombre));
    }

    /**
     * GET /api/social/stats/{recetaId}
     * Estadísticas de compartidos por red social para una receta.
     * Retorna: [["whatsapp", 5], ["facebook", 3], ...]
     */
    @GetMapping("/stats/{recetaId}")
    public ResponseEntity<?> getStats(@PathVariable Long recetaId) {
        List<Object[]> stats = socialService.estadisticasPorRedSocial(recetaId);
        // Convertir a formato más amigable para el frontend
        var resultado = stats.stream()
                .map(row -> Map.of("red", row[0], "total", row[1]))
                .toList();
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "ms-social"));
    }

    

    /**
     * POST /api/social/compartir
     * Registra que el usuario autenticado compartió una receta.
     * El frontend llama a esto cuando el usuario hace clic en un botón de compartir.
     *
     * Body: { "recetaId": 1, "recetaNombre": "Pasta Carbonara", "redSocial": "whatsapp" }
     *
     * Respuesta (201):
     * { "id": 5, "recetaId": 1, "redSocial": "whatsapp", "urlCompartir": "...", ... }
     */
    @PostMapping("/compartir")
    public ResponseEntity<?> compartir(@Valid @RequestBody CompartirRequest dto,
                                       Authentication auth) {
        // El usuario se extrae del JWT (OWASP A04 – nunca del body)
        String username = auth.getName();
        CompartirResponse respuesta = socialService.registrar(dto, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    /**
     * GET /api/social/mis-compartidos
     * Historial de compartidos del usuario autenticado.
     */
    @GetMapping("/mis-compartidos")
    public ResponseEntity<List<CompartirResponse>> misCompartidos(Authentication auth) {
        return ResponseEntity.ok(socialService.historialUsuario(auth.getName()));
    }
}
