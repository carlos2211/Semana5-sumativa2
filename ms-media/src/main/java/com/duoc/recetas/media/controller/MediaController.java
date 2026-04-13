package com.duoc.recetas.media.controller;

import com.duoc.recetas.media.model.MediaFile;
import com.duoc.recetas.media.service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;


@RestController
@RequestMapping("/api/media")
public class MediaController {

    @Autowired
    private MediaService mediaService;

  

    /**
     * GET /api/media/archivo/{nombreArchivo}
     * Sirve un archivo multimedia desde disco.
     * El nombre es un UUID + extensión (nunca información sensible).
     */
    @GetMapping("/archivo/{nombreArchivo}")
    public ResponseEntity<Resource> servirArchivo(
            @PathVariable String nombreArchivo) {
        try {
            Path filePath = mediaService.getRutaArchivo(nombreArchivo);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // Detectar tipo de contenido desde la extensión
            String contentType = detectarContentType(nombreArchivo);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (IllegalArgumentException e) {
            // Path traversal bloqueado
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "ms-media"));
    }

    

    /**
     * GET /api/media/receta/{recetaId}?tipo=imagen
     * Lista archivos de una receta. Parámetro 'tipo' es opcional (imagen|video).
     */
    @GetMapping("/receta/{recetaId}")
    public ResponseEntity<List<MediaFile>> listarPorReceta(
            @PathVariable Long recetaId,
            @RequestParam(required = false) String tipo) {

        List<MediaFile> archivos = (tipo != null && !tipo.isBlank())
                ? mediaService.listarPorRecetaYTipo(recetaId, tipo)
                : mediaService.listarPorReceta(recetaId);

        return ResponseEntity.ok(archivos);
    }

    /**
     * POST /api/media/receta/{recetaId}
     * Sube un archivo (foto o video) a una receta. Requiere JWT. [S5]
     *
     * Form-data: campo 'archivo' con el fichero multipart.
     */
    @PostMapping("/receta/{recetaId}")
    public ResponseEntity<?> subirArchivo(
            @PathVariable Long recetaId,
            @RequestParam("archivo") MultipartFile file,
            Principal principal) {
        try {
            MediaFile guardado = mediaService.subirArchivo(recetaId, file, principal.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al guardar el archivo en el servidor"));
        }
    }

    /**
     * DELETE /api/media/{id}
     * Elimina un archivo multimedia. Requiere JWT. [S5]
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            mediaService.eliminar(id);
            return ResponseEntity.ok(Map.of("mensaje", "Archivo eliminado correctamente"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al eliminar el archivo del servidor"));
        }
    }

    

    private String detectarContentType(String nombre) {
        String n = nombre.toLowerCase();
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".png"))  return "image/png";
        if (n.endsWith(".gif"))  return "image/gif";
        if (n.endsWith(".webp")) return "image/webp";
        if (n.endsWith(".mp4"))  return "video/mp4";
        if (n.endsWith(".webm")) return "video/webm";
        return "application/octet-stream";
    }
}
