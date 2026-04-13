package com.duoc.recetas.comentarios.dto;

import jakarta.validation.constraints.*;

/**
 * DTO de solicitud para crear un comentario.
 * Validado con @Valid antes de llegar al servicio (OWASP A03).
 */
public class ComentarioRequest {

    @NotBlank(message = "El texto del comentario es obligatorio")
    @Size(min = 5, max = 1000,
          message = "El comentario debe tener entre 5 y 1000 caracteres")
    private String texto;

    @Min(value = 1, message = "La valoración mínima es 1 estrella")
    @Max(value = 5, message = "La valoración máxima es 5 estrellas")
    private int valoracion;

    public String getTexto()          { return texto; }
    public void setTexto(String v)    { this.texto = v; }
    public int getValoracion()        { return valoracion; }
    public void setValoracion(int v)  { this.valoracion = v; }
}
