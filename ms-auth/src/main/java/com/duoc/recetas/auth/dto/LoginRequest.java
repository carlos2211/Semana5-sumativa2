package com.duoc.recetas.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de solicitud de login.
 * Se valida antes de procesar (OWASP A03 – evitar entradas maliciosas).
 */
public class LoginRequest {

    @NotBlank(message = "El username es obligatorio")
    @Size(max = 50, message = "Username demasiado largo")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, max = 100, message = "Contraseña fuera de rango permitido")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String v) { this.username = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { this.password = v; }
}
