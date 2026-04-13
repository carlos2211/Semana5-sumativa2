package com.duoc.recetas.recetas.model;

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "RECETAS", schema = "RECETAS_APP")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "receta_gen")
    @SequenceGenerator(name = "receta_gen", sequenceName = "RECETAS_APP.RECETA_SEQ",
                       allocationSize = 1)
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 200)
    private String nombre;

    @Column(name = "TIPO_COCINA", length = 100)
    private String tipoCocina;

    @Column(name = "PAIS_ORIGEN", length = 100)
    private String paisOrigen;

    @Column(name = "DIFICULTAD", length = 50)
    private String dificultad;

    @Column(name = "TIEMPO_COCCION")
    private int tiempoCoccion;

    @Column(name = "DESCRIPCION", length = 2000)
    private String descripcion;

    @Column(name = "IMAGEN", length = 500)
    private String imagen;

    @Column(name = "POPULAR", nullable = false)
    private boolean popular;

    @Column(name = "ACTIVO", nullable = false)
    private boolean activo = true;

    @Column(name = "CREADO_POR", length = 50)
    private String creadoPor;

    @Column(name = "FECHA_CREACION")
    private LocalDate fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) fechaCreacion = LocalDate.now();
    }

    public Receta() {}

    
    public Long getId()              { return id; }
    public String getNombre()        { return nombre; }
    public String getTipoCocina()    { return tipoCocina; }
    public String getPaisOrigen()    { return paisOrigen; }
    public String getDificultad()    { return dificultad; }
    public int getTiempoCoccion()    { return tiempoCoccion; }
    public String getDescripcion()   { return descripcion; }
    public String getImagen()        { return imagen; }
    public boolean isPopular()       { return popular; }
    public boolean isActivo()        { return activo; }
    public String getCreadoPor()     { return creadoPor; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }

   
    public void setNombre(String v)       { this.nombre = v; }
    public void setTipoCocina(String v)   { this.tipoCocina = v; }
    public void setPaisOrigen(String v)   { this.paisOrigen = v; }
    public void setDificultad(String v)   { this.dificultad = v; }
    public void setTiempoCoccion(int v)   { this.tiempoCoccion = v; }
    public void setDescripcion(String v)  { this.descripcion = v; }
    public void setImagen(String v)       { this.imagen = v; }
    public void setPopular(boolean v)     { this.popular = v; }
    public void setActivo(boolean v)      { this.activo = v; }
    public void setCreadoPor(String v)    { this.creadoPor = v; }
}
