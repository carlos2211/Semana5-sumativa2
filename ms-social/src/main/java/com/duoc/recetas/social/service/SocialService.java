package com.duoc.recetas.social.service;

import com.duoc.recetas.social.dto.CompartirRequest;
import com.duoc.recetas.social.dto.CompartirResponse;
import com.duoc.recetas.social.dto.LinksCompartir;
import com.duoc.recetas.social.model.Compartido;
import com.duoc.recetas.social.repository.CompartidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class SocialService {

    @Autowired
    private CompartidoRepository repo;

    @Value("${app.base-url}")
    private String baseUrl;

    

    /**
     * Genera todos los links de compartir para una receta.
     * Se llama cuando el usuario abre el modal de "Compartir".
     *
     * @param recetaId     ID de la receta
     * @param recetaNombre Nombre de la receta (viene del frontend, ya cargado de ms-recetas)
     */
    public LinksCompartir generarLinks(Long recetaId, String recetaNombre) {
        // URL directa a la receta en el frontend
        String urlReceta = baseUrl + "/recetas/" + recetaId;

        // Texto de descripción para compartir (saneado)
        String nombre  = sanitize(recetaNombre);
        String texto   = "¡Mira esta receta de " + nombre + "!";
        String textoEnc = encode(texto);
        String urlEnc   = encode(urlReceta);

        LinksCompartir links = new LinksCompartir();
        links.setRecetaId(recetaId);
        links.setRecetaNombre(nombre);
        links.setUrlDirecta(urlReceta);

        // WhatsApp: abre el chat nativo con el texto predefinido
        links.setWhatsapp("https://wa.me/?text=" + textoEnc + "%20" + urlEnc);

        // Facebook: abre el diálogo de compartir con la URL
        links.setFacebook("https://www.facebook.com/sharer/sharer.php?u=" + urlEnc);

        // Twitter / X: abre un tweet predefinido
        links.setTwitter("https://twitter.com/intent/tweet?url=" + urlEnc
                         + "&text=" + textoEnc);

        // Instagram: no tiene API de compartir web directa.
        // Se muestra la URL para que el usuario la copie manualmente.
        links.setInstagram(urlReceta);

        // Total de compartidos histórico
        links.setTotalCompartidos(repo.countByRecetaId(recetaId));

        return links;
    }

    /** Estadísticas de compartidos por red social para una receta. */
    public List<Object[]> estadisticasPorRedSocial(Long recetaId) {
        return repo.contarPorRedSocial(recetaId);
    }



    /**
     * Registra en BD que el usuario compartió la receta en una red social.
     * Se llama cuando el usuario hace clic en un botón de "Compartir".
     *
     * @param dto      Datos del compartido (recetaId, redSocial, recetaNombre)
     * @param username Usuario autenticado (extraído del JWT en el controller)
     */
    @Transactional
    public CompartirResponse registrar(CompartirRequest dto, String username) {
        // Generar la URL de compartir correcta para la red indicada
        LinksCompartir links = generarLinks(dto.getRecetaId(), dto.getRecetaNombre());
        String urlCompartir  = resolverUrl(dto.getRedSocial(), links);

        Compartido c = new Compartido();
        c.setRecetaId(dto.getRecetaId());
        c.setRecetaNombre(sanitize(dto.getRecetaNombre()));
        c.setRedSocial(dto.getRedSocial());
        c.setUrlCompartir(urlCompartir);
        // OWASP A04: el autor siempre viene del JWT, nunca del body
        c.setCompartidoPor(username);

        return CompartirResponse.from(repo.save(c));
    }

    /** Historial de compartidos de un usuario. */
    public List<CompartirResponse> historialUsuario(String username) {
        return repo.findByCompartidoPorOrderByFechaCompartidoDesc(username)
                   .stream()
                   .map(CompartirResponse::from)
                   .collect(Collectors.toList());
    }



    /** Resuelve qué URL usar según la red social seleccionada. */
    private String resolverUrl(String redSocial, LinksCompartir links) {
        return switch (redSocial) {
            case "whatsapp"   -> links.getWhatsapp();
            case "facebook"   -> links.getFacebook();
            case "twitter"    -> links.getTwitter();
            case "instagram"  -> links.getInstagram();
            case "web", "copiar" -> links.getUrlDirecta();
            default           -> links.getUrlDirecta();
        };
    }

    /**
     * Codifica un string para incluirlo como parámetro de URL.
     * OWASP A03 – previene inyección en parámetros de query string.
     */
    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * Elimina caracteres peligrosos del nombre de receta antes de incluirlo en URLs.
     * OWASP A03 – XSS y Open Redirect prevention.
     */
    private String sanitize(String input) {
        if (input == null) return "Receta";
        return input.trim()
                    .replaceAll("[<>\"'\\[\\]{}|\\\\^`]", "")
                    .substring(0, Math.min(input.trim().length(), 200));
    }
}
