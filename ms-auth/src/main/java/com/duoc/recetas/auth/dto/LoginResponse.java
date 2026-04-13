package com.duoc.recetas.auth.dto;

/**
 * DTO de respuesta exitosa de login.
 * Se devuelve al frontend para que almacene el token y lo use en cada petición.
 */
public class LoginResponse {

    private String token;
    private String type = "Bearer";
    private String username;
    private String role;
    private long expiresIn;  // milisegundos hasta expiración

    public LoginResponse(String token, String username, String role, long expiresIn) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.expiresIn = expiresIn;
    }

    public String getToken() { return token; }
    public String getType() { return type; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public long getExpiresIn() { return expiresIn; }
}
