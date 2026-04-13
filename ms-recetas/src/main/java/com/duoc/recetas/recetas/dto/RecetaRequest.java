package com.duoc.recetas.recetas.dto;

import jakarta.validation.constraints.*;


public class RecetaRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200, message = "El nombre no puede superar 200 caracteres")
    private String nombre;

    @Size(max = 100)
    private String tipoCocina;

    @Size(max = 100)
    private String paisOrigen;

    @Pattern(regexp = "Fácil|Media|Difícil",
             message = "La dificultad debe ser: Fácil, Media o Difícil")
    private String dificultad;

    @Min(value = 1, message = "El tiempo debe ser mayor a 0")
    @Max(value = 1440, message = "El tiempo no puede superar 1440 minutos (24h)")
    private int tiempoCoccion;

    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
    private String descripcion;

    @Size(max = 500)
    private String imagen;

    private boolean popular;

    // Getters y Setters
    public String getNombre()       { return nombre; }
    public void setNombre(String v) { this.nombre = v; }
    public String getTipoCocina()       { return tipoCocina; }
    public void setTipoCocina(String v) { this.tipoCocina = v; }
    public String getPaisOrigen()       { return paisOrigen; }
    public void setPaisOrigen(String v) { this.paisOrigen = v; }
    public String getDificultad()       { return dificultad; }
    public void setDificultad(String v) { this.dificultad = v; }
    public int getTiempoCoccion()       { return tiempoCoccion; }
    public void setTiempoCoccion(int v) { this.tiempoCoccion = v; }
    public String getDescripcion()       { return descripcion; }
    public void setDescripcion(String v) { this.descripcion = v; }
    public String getImagen()       { return imagen; }
    public void setImagen(String v) { this.imagen = v; }
    public boolean isPopular()       { return popular; }
    public void setPopular(boolean v){ this.popular = v; }
}
