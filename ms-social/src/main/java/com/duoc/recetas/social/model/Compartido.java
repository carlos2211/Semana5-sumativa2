package com.duoc.recetas.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "COMPARTIDOS", schema = "RECETAS_SOCIAL")
public class Compartido {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "compartido_gen")
    @SequenceGenerator(name = "compartido_gen",
                       sequenceName = "RECETAS_SOCIAL.COMPARTIDO_SEQ",
                       allocationSize = 1)
    private Long id;

    @Column(name = "RECETA_ID", nullable = false)
    private Long recetaId;

    // Denormalizado: guardamos el nombre para no depender de ms-recetas en consultas
    @Column(name = "RECETA_NOMBRE", length = 200)
    private String recetaNombre;

    // whatsapp | facebook | twitter | instagram | web | copiar
    @Column(name = "RED_SOCIAL", nullable = false, length = 50)
    private String redSocial;

    @Column(name = "URL_COMPARTIR", nullable = false, length = 1000)
    private String urlCompartir;

    // Extraído del JWT, nunca del body del request
    @Column(name = "COMPARTIDO_POR", nullable = false, length = 50)
    private String compartidoPor;

    @Column(name = "FECHA_COMPARTIDO", nullable = false)
    private LocalDateTime fechaCompartido;

    @PrePersist
    public void prePersist() {
        if (fechaCompartido == null) fechaCompartido = LocalDateTime.now();
    }

    public Compartido() {}

    
    public Long getId()                        { return id; }
    public Long getRecetaId()                  { return recetaId; }
    public String getRecetaNombre()            { return recetaNombre; }
    public String getRedSocial()               { return redSocial; }
    public String getUrlCompartir()            { return urlCompartir; }
    public String getCompartidoPor()           { return compartidoPor; }
    public LocalDateTime getFechaCompartido()  { return fechaCompartido; }

    
    public void setRecetaId(Long v)           { this.recetaId = v; }
    public void setRecetaNombre(String v)     { this.recetaNombre = v; }
    public void setRedSocial(String v)        { this.redSocial = v; }
    public void setUrlCompartir(String v)     { this.urlCompartir = v; }
    public void setCompartidoPor(String v)    { this.compartidoPor = v; }
    public void setFechaCompartido(LocalDateTime v) { this.fechaCompartido = v; }
}
