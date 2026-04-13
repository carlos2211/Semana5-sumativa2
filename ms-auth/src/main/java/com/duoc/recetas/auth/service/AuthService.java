package com.duoc.recetas.auth.service;

import com.duoc.recetas.auth.dto.LoginRequest;
import com.duoc.recetas.auth.dto.LoginResponse;
import com.duoc.recetas.auth.repository.UsuarioRepository;
import com.duoc.recetas.auth.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // Constructor injection — elimina field injection (SonarQube S6813)
    public AuthService(UsuarioRepository usuarioRepo,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Autentica un usuario y retorna un JWT si las credenciales son correctas.
     * Lanza IllegalArgumentException con mensaje genérico si falla.
     */
    public LoginResponse login(LoginRequest request) {
        // Sanitizar entrada (OWASP A03): trim y limitar caracteres peligrosos
        String username = sanitize(request.getUsername());
        String password = request.getPassword();

        // findByUsernameAndActivoTrue evita logins con cuentas deshabilitadas
        var usuario = usuarioRepo.findByUsernameAndActivoTrue(username)
                // OWASP A09: mensaje genérico (no revelar si username existe o no)
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        // OWASP A02: comparar contraseña con hash BCrypt almacenado
        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }

        // Generar JWT firmado
        String token = jwtUtil.generateToken(usuario.getUsername(), usuario.getRole());

        return new LoginResponse(token, usuario.getUsername(), usuario.getRole(), jwtExpiration);
    }

    /**
     * Valida un token JWT. Retorna username si válido, null si no.
     */
    public String validateToken(String token) {
        if (token == null || !jwtUtil.validateToken(token)) {
            return null;
        }
        return jwtUtil.extractUsername(token);
    }

    /**
     * Sanitiza strings de entrada: elimina caracteres peligrosos.
     * OWASP A03 – Injection Prevention.
     */
    private String sanitize(String input) {
        if (input == null) return "";
        return input.trim()
                    .replaceAll("[<>\"'%;()&+]", "")
                    .substring(0, Math.min(input.length(), 50));
    }
}