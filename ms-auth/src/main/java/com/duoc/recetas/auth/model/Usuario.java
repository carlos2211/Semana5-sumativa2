package com.duoc.recetas.auth.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "USUARIOS", schema = "RECETAS_AUTH")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "usuario_gen")
    @SequenceGenerator(name = "usuario_gen", sequenceName = "RECETAS_AUTH.USUARIO_SEQ",
                       allocationSize = 1)
    private Long id;

    @Column(name = "USERNAME", nullable = false, unique = true, length = 50)
    private String username;

    // BCrypt hash de la contraseña (nunca texto plano)
    @Column(name = "PASSWORD", nullable = false, length = 255)
    private String password;

    // USER o ADMIN
    @Column(name = "ROLE", nullable = false, length = 20)
    private String role;

    // Permite deshabilitar sin borrar (buena práctica de seguridad)
    @Column(name = "ACTIVO", nullable = false)
    private boolean activo = true;

    @Column(name = "FECHA_CREACION")
    private LocalDate fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDate.now();
        }
    }

    public Usuario() {
        // Constructor requerido por JPA
    }

    // Getters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public boolean isActivo() { return activo; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setUsername(String v) { this.username = v; }
    public void setPassword(String v) { this.password = v; }
    public void setRole(String v) { this.role = v; }
    public void setActivo(boolean v) { this.activo = v; }
    public void setFechaCreacion(LocalDate v) { this.fechaCreacion = v; }
}