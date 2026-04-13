package com.duoc.recetas.social.dto;


public class LinksCompartir {

    private Long recetaId;
    private String recetaNombre;
    private String whatsapp;
    private String facebook;
    private String twitter;
    private String instagram; // Instagram no tiene API de compartir directa, muestra el link
    private String urlDirecta; // URL pública de la receta en el sitio
    private long totalCompartidos; // Cuántas veces se ha compartido en total

    public LinksCompartir() {}

    // ─── Getters ─────────────────────────────────────────────────────────────
    public Long getRecetaId()          { return recetaId; }
    public String getRecetaNombre()    { return recetaNombre; }
    public String getWhatsapp()        { return whatsapp; }
    public String getFacebook()        { return facebook; }
    public String getTwitter()         { return twitter; }
    public String getInstagram()       { return instagram; }
    public String getUrlDirecta()      { return urlDirecta; }
    public long getTotalCompartidos()  { return totalCompartidos; }

    // ─── Setters ─────────────────────────────────────────────────────────────
    public void setRecetaId(Long v)         { this.recetaId = v; }
    public void setRecetaNombre(String v)   { this.recetaNombre = v; }
    public void setWhatsapp(String v)       { this.whatsapp = v; }
    public void setFacebook(String v)       { this.facebook = v; }
    public void setTwitter(String v)        { this.twitter = v; }
    public void setInstagram(String v)      { this.instagram = v; }
    public void setUrlDirecta(String v)     { this.urlDirecta = v; }
    public void setTotalCompartidos(long v) { this.totalCompartidos = v; }
}
