package com.duoc.recetas.comentarios.dto;

import com.duoc.recetas.comentarios.model.Comentario;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para un comentario individual.
 * Nunca se expone la entidad JPA directamente (evita referencias circulares
 * y controla qué datos se envían al frontend).
 */
public class ComentarioResponse {

    private Long id;
    private Long recetaId;
    private String texto;
    private int valoracion;
    private String autor;
    private LocalDateTime fechaComentario;

    /** Convierte entidad → DTO. Método factory estático para legibilidad. */
    public static ComentarioResponse from(Comentario c) {
        ComentarioResponse dto = new ComentarioResponse();
        dto.id               = c.getId();
        dto.recetaId         = c.getRecetaId();
        dto.texto            = c.getTexto();
        dto.valoracion       = c.getValoracion();
        dto.autor            = c.getAutor();
        dto.fechaComentario  = c.getFechaComentario();
        return dto;
    }

    public Long getId()                       { return id; }
    public Long getRecetaId()                 { return recetaId; }
    public String getTexto()                  { return texto; }
    public int getValoracion()                { return valoracion; }
    public String getAutor()                  { return autor; }
    public LocalDateTime getFechaComentario() { return fechaComentario; }
}
