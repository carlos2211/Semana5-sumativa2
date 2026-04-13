package com.duoc.recetas.media.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "MEDIA_FILES", schema = "RECETAS_MEDIA")
public class MediaFile {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "media_gen")
    @SequenceGenerator(name = "media_gen", sequenceName = "RECETAS_MEDIA.MEDIA_FILE_SEQ",
                       allocationSize = 1)
    private Long id;

    // Referencia lógica a la receta (no FK JPA: desacoplamiento de microservicios)
    @Column(name = "RECETA_ID", nullable = false)
    private Long recetaId;

    @Column(name = "NOMBRE_ORIGINAL", nullable = false, length = 255)
    private String nombreOriginal;

    // Nombre en disco: UUID + extensión (evita colisiones y path traversal)
    @Column(name = "NOMBRE_ALMACENADO", nullable = false, unique = true, length = 255)
    private String nombreAlmacenado;

    // "imagen" o "video"
    @Column(name = "TIPO", nullable = false, length = 10)
    private String tipo;

    @Column(name = "MIME_TYPE", length = 100)
    private String mimeType;

    @Column(name = "TAMANO_BYTES")
    private long tamanoBytes;

    @Column(name = "URL_ACCESO", nullable = false, length = 500)
    private String urlAcceso;

    @Column(name = "SUBIDO_POR", length = 50)
    private String subidoPor;

    @Column(name = "FECHA_SUBIDA", nullable = false)
    private LocalDateTime fechaSubida;

    @PrePersist
    public void prePersist() {
        if (fechaSubida == null) fechaSubida = LocalDateTime.now();
    }

    public MediaFile() {}

    
    public Long getId()                 { return id; }
    public Long getRecetaId()           { return recetaId; }
    public String getNombreOriginal()   { return nombreOriginal; }
    public String getNombreAlmacenado() { return nombreAlmacenado; }
    public String getTipo()             { return tipo; }
    public String getMimeType()         { return mimeType; }
    public long getTamanoBytes()        { return tamanoBytes; }
    public String getUrlAcceso()        { return urlAcceso; }
    public String getSubidoPor()        { return subidoPor; }
    public LocalDateTime getFechaSubida() { return fechaSubida; }

    
    public void setRecetaId(Long v)           { this.recetaId = v; }
    public void setNombreOriginal(String v)   { this.nombreOriginal = v; }
    public void setNombreAlmacenado(String v) { this.nombreAlmacenado = v; }
    public void setTipo(String v)             { this.tipo = v; }
    public void setMimeType(String v)         { this.mimeType = v; }
    public void setTamanoBytes(long v)        { this.tamanoBytes = v; }
    public void setUrlAcceso(String v)        { this.urlAcceso = v; }
    public void setSubidoPor(String v)        { this.subidoPor = v; }
    public void setFechaSubida(LocalDateTime v){ this.fechaSubida = v; }
}
