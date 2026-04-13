package com.duoc.recetas.auth.controller;

import com.duoc.recetas.auth.dto.LoginRequest;
import com.duoc.recetas.auth.dto.LoginResponse;
import com.duoc.recetas.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // Constructor injection — elimina field injection (SonarQube S6813)
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * LOGIN – Autentica usuario y retorna JWT.
     * POST /api/auth/login
     * Body: { "username": "chef", "password": "chef123" }
     */
    @PostMapping("/login")
    public ResponseEntity<Object> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // OWASP A09: mensaje genérico, no revelar causa específica
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Credenciales inválidas"));
        }
    }

    /**
     * VALIDATE – Verifica si un JWT es válido.
     * POST /api/auth/validate
     * Body: { "token": "eyJ..." }
     */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String username = authService.validateToken(token);

        if (username != null) {
            return ResponseEntity.ok(Map.of("valid", true, "username", username));
        }
        return ResponseEntity.ok(Map.of("valid", false));
    }

    /**
     * HEALTH CHECK – para monitoreo básico del microservicio.
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "ms-auth"));
    }
}