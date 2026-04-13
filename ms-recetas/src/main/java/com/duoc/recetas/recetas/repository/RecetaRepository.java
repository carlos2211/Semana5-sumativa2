package com.duoc.recetas.recetas.repository;

import com.duoc.recetas.recetas.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;


@Repository
public interface RecetaRepository extends JpaRepository<Receta, Long> {

    // Busca solo recetas activas por ID
    Optional<Receta> findByIdAndActivoTrue(Long id);

    // Todas las recetas activas
    List<Receta> findByActivoTrue();

    // Populares activas (para la sección de portada)
    List<Receta> findByPopularTrueAndActivoTrue();

    // Las 4 más recientes activas (orden inverso por ID)
    List<Receta> findTop4ByActivoTrueOrderByIdDesc();

    // Búsqueda de texto en múltiples campos (solo activas)
    List<Receta> findByActivoTrueAndNombreContainingIgnoreCaseOrActivoTrueAndTipoCocinaContainingIgnoreCaseOrActivoTrueAndPaisOrigenContainingIgnoreCaseOrActivoTrueAndDificultadContainingIgnoreCase(
        String nombre, String tipoCocina, String paisOrigen, String dificultad);
}
