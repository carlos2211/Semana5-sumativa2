package com.duoc.recetas.comentarios.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad Comentario – almacenada en el esquema RECETAS_CMTS de Oracle.
 *
 * Desacoplamiento total: recetaId es solo Long (no FK JPA a otra entidad).
 * Así el microservicio es independiente de ms-recetas a nivel de base de datos.
 *
 * Valoración de 1 a 5 estrellas.
 * El texto se sanea en el servicio antes de persistir (OWASP A03).
 */
@Entity
@Table(name = "COMENTARIOS", schema = "RECETAS_CMTS")
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "comentario_gen")
    @SequenceGenerator(name = "comentario_gen",
                       sequenceName = "RECETAS_CMTS.COMENTARIO_SEQ",
                       allocationSize = 1)
    private Long id;

    // Referencia lógica a la receta (sin FK JPA entre microservicios)
    @Column(name = "RECETA_ID", nullable = false)
    private Long recetaId;

    @Column(name = "TEXTO", nullable = false, length = 1000)
    private String texto;

    // 1 a 5 estrellas — validado también a nivel BD (CHECK constraint)
    @Column(name = "VALORACION", nullable = false)
    private int valoracion;

    // Username extraído del JWT (nunca del body del request)
    @Column(name = "AUTOR", nullable = false, length = 50)
    private String autor;

    @Column(name = "FECHA_COMENTARIO", nullable = false)
    private LocalDateTime fechaComentario;

    // Soft-delete para no perder historial
    @Column(name = "ACTIVO", nullable = false)
    private boolean activo = true;

    @PrePersist
    public void prePersist() {
        if (fechaComentario == null) fechaComentario = LocalDateTime.now();
    }

    public Comentario() {}

    // ─── Getters ─────────────────────────────────────────────────────────────
    public Long getId()                       { return id; }
    public Long getRecetaId()                 { return recetaId; }
    public String getTexto()                  { return texto; }
    public int getValoracion()                { return valoracion; }
    public String getAutor()                  { return autor; }
    public LocalDateTime getFechaComentario() { return fechaComentario; }
    public boolean isActivo()                 { return activo; }

    // ─── Setters ─────────────────────────────────────────────────────────────
    public void setRecetaId(Long v)           { this.recetaId = v; }
    public void setTexto(String v)            { this.texto = v; }
    public void setValoracion(int v)          { this.valoracion = v; }
    public void setAutor(String v)            { this.autor = v; }
    public void setFechaComentario(LocalDateTime v) { this.fechaComentario = v; }
    public void setActivo(boolean v)          { this.activo = v; }
}
