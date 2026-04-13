package com.duoc.recetas.social.dto;

import com.duoc.recetas.social.model.Compartido;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para un compartido registrado.
 */
public class CompartirResponse {

    private Long id;
    private Long recetaId;
    private String recetaNombre;
    private String redSocial;
    private String urlCompartir;
    private String compartidoPor;
    private LocalDateTime fechaCompartido;

    public static CompartirResponse from(Compartido c) {
        CompartirResponse dto = new CompartirResponse();
        dto.id              = c.getId();
        dto.recetaId        = c.getRecetaId();
        dto.recetaNombre    = c.getRecetaNombre();
        dto.redSocial       = c.getRedSocial();
        dto.urlCompartir    = c.getUrlCompartir();
        dto.compartidoPor   = c.getCompartidoPor();
        dto.fechaCompartido = c.getFechaCompartido();
        return dto;
    }

    public Long getId()                        { return id; }
    public Long getRecetaId()                  { return recetaId; }
    public String getRecetaNombre()            { return recetaNombre; }
    public String getRedSocial()               { return redSocial; }
    public String getUrlCompartir()            { return urlCompartir; }
    public String getCompartidoPor()           { return compartidoPor; }
    public LocalDateTime getFechaCompartido()  { return fechaCompartido; }
}
