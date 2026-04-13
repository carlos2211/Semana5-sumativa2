package com.duoc.recetas.comentarios.dto;

/**
 * DTO de resumen de valoraciones de una receta.
 * El frontend lo usa para mostrar el promedio de estrellas y el contador.
 */
public class ResumenValoracion {

    private Long recetaId;
    private double promedio;       // Promedio de valoraciones (1.0 – 5.0)
    private long totalComentarios; // Cantidad total de comentarios

    public ResumenValoracion(Long recetaId, double promedio, long totalComentarios) {
        this.recetaId         = recetaId;
        this.promedio         = promedio;
        this.totalComentarios = totalComentarios;
    }

    public Long getRecetaId()          { return recetaId; }
    public double getPromedio()        { return promedio; }
    public long getTotalComentarios()  { return totalComentarios; }
}
