package com.duoc.recetas.media.service;

import com.duoc.recetas.media.model.MediaFile;
import com.duoc.recetas.media.repository.MediaFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Set;
import java.util.UUID;


@Service
public class MediaService {

    @Autowired
    private MediaFileRepository mediaRepo;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.upload.allowed-types}")
    private String allowedTypesRaw;

    // Tipos MIME permitidos (whitelist)
    private static final long MAX_BYTES = 50L * 1024 * 1024; // 50 MB

    /**
     * Sube un archivo y guarda sus metadatos en la BD.
     * @param recetaId  ID de la receta a la que pertenece
     * @param file      Archivo multipart recibido del frontend
     * @param username  Usuario autenticado (extraído del JWT)
     */
    @Transactional
    public MediaFile subirArchivo(Long recetaId, MultipartFile file, String username)
            throws IOException {

        // 1) Validar que viene un archivo
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("No se recibió ningún archivo");
        }

        // 2) Validar tipo MIME (whitelist, OWASP A04)
        String mimeType = file.getContentType();
        Set<String> permitidos = Set.of(allowedTypesRaw.split(","));
        if (mimeType == null || !permitidos.contains(mimeType.trim())) {
            throw new IllegalArgumentException(
                "Tipo de archivo no permitido: " + mimeType +
                ". Solo se aceptan imágenes (jpeg, png, gif, webp) y videos (mp4, webm).");
        }

        // 3) Validar tamaño
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("El archivo supera el límite de 50 MB");
        }

        // 4) Determinar extensión desde el tipo MIME (no del nombre original)
        String extension = extensionDesdeMime(mimeType);
        String tipo      = mimeType.startsWith("image/") ? "imagen" : "video";

        // 5) Generar nombre único en disco (UUID, evita colisiones y path traversal)
        String nombreAlmacenado = UUID.randomUUID().toString() + extension;

        // 6) Guardar archivo en disco
        Path dirPath  = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dirPath);
        Path destino  = dirPath.resolve(nombreAlmacenado);
        Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        // 7) Persistir metadatos en BD
        MediaFile mf = new MediaFile();
        mf.setRecetaId(recetaId);
        mf.setNombreOriginal(limpiarNombreOriginal(file.getOriginalFilename()));
        mf.setNombreAlmacenado(nombreAlmacenado);
        mf.setTipo(tipo);
        mf.setMimeType(mimeType);
        mf.setTamanoBytes(file.getSize());
        mf.setUrlAcceso("/api/media/archivo/" + nombreAlmacenado);
        mf.setSubidoPor(username);

        return mediaRepo.save(mf);
    }

    /** Lista todos los archivos de una receta. */
    public List<MediaFile> listarPorReceta(Long recetaId) {
        return mediaRepo.findByRecetaId(recetaId);
    }

    /** Lista solo imágenes o solo videos de una receta. */
    public List<MediaFile> listarPorRecetaYTipo(Long recetaId, String tipo) {
        return mediaRepo.findByRecetaIdAndTipo(recetaId, tipo);
    }

    /**
     * Elimina un archivo: físico del disco + registro en BD.
     * Solo el usuario que lo subió o un ADMIN puede eliminarlo (validar en controller).
     */
    @Transactional
    public void eliminar(Long mediaId) throws IOException {
        MediaFile mf = mediaRepo.findById(mediaId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Archivo no encontrado: " + mediaId));

        // Eliminar del disco
        Path filePath = Paths.get(uploadDir).toAbsolutePath()
                             .resolve(mf.getNombreAlmacenado()).normalize();
        Files.deleteIfExists(filePath);

        // Eliminar de BD
        mediaRepo.delete(mf);
    }

    /**
     * Retorna la ruta en disco de un archivo por su nombre almacenado.
     * Usado por el controller para servir el archivo con Resource.
     * Se valida que el nombre no contenga separadores de path (path traversal).
     */
    public Path getRutaArchivo(String nombreAlmacenado) {
        // OWASP A03 – prevenir path traversal: el nombre no puede tener '/' ni '\'
        if (nombreAlmacenado.contains("/") || nombreAlmacenado.contains("\\")
                || nombreAlmacenado.contains("..")) {
            throw new IllegalArgumentException("Nombre de archivo inválido");
        }
        return Paths.get(uploadDir).toAbsolutePath()
                    .resolve(nombreAlmacenado).normalize();
    }

   

    private String extensionDesdeMime(String mimeType) {
        return switch (mimeType) {
            case "image/jpeg"  -> ".jpg";
            case "image/png"   -> ".png";
            case "image/gif"   -> ".gif";
            case "image/webp"  -> ".webp";
            case "video/mp4"   -> ".mp4";
            case "video/webm"  -> ".webm";
            default            -> ".bin";
        };
    }

    /** Limpia el nombre original para almacenar en BD (solo metadato, nunca se usa como ruta). */
    private String limpiarNombreOriginal(String nombre) {
        if (nombre == null) return "archivo";
        // Eliminar caracteres peligrosos, mantener solo nombre limpio
        return nombre.replaceAll("[^a-zA-Z0-9._\\-]", "_")
                     .substring(0, Math.min(nombre.length(), 200));
    }
}
