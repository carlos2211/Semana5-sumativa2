package com.duoc.recetas.comentarios.repository;

import com.duoc.recetas.comentarios.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA de Comentarios.
 * Queries parametrizadas con JPQL → previene SQL Injection (OWASP A03).
 */
@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    // Comentarios activos de una receta, del más reciente al más antiguo
    List<Comentario> findByRecetaIdAndActivoTrueOrderByFechaComentarioDesc(Long recetaId);

    // Comentarios de un usuario específico (activos)
    List<Comentario> findByAutorAndActivoTrue(String autor);

    // Promedio de valoración de una receta (JPQL, no SQL nativo)
    @Query("SELECT AVG(c.valoracion) FROM Comentario c WHERE c.recetaId = :recetaId AND c.activo = true")
    Optional<Double> calcularPromedio(@Param("recetaId") Long recetaId);

    // Cantidad de comentarios activos de una receta
    @Query("SELECT COUNT(c) FROM Comentario c WHERE c.recetaId = :recetaId AND c.activo = true")
    long contarPorReceta(@Param("recetaId") Long recetaId);

    // Buscar comentario activo por ID (para validar propietario antes de eliminar)
    Optional<Comentario> findByIdAndActivoTrue(Long id);
}
