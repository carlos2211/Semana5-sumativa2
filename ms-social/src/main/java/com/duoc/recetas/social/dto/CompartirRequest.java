package com.duoc.recetas.social.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public class CompartirRequest {

    // ID de la receta que se comparte
    private Long recetaId;

    // Nombre de la receta (denormalizado para no llamar a ms-recetas)
    @Size(max = 200)
    private String recetaNombre;

    // Whitelist de redes permitidas (OWASP A03 – validación de entrada)
    @NotBlank(message = "La red social es obligatoria")
    @Pattern(regexp = "whatsapp|facebook|twitter|instagram|web|copiar",
             message = "Red social no válida. Opciones: whatsapp, facebook, twitter, instagram, web, copiar")
    private String redSocial;

    public Long getRecetaId()          { return recetaId; }
    public void setRecetaId(Long v)    { this.recetaId = v; }
    public String getRecetaNombre()        { return recetaNombre; }
    public void setRecetaNombre(String v)  { this.recetaNombre = v; }
    public String getRedSocial()       { return redSocial; }
    public void setRedSocial(String v) { this.redSocial = v; }
}
