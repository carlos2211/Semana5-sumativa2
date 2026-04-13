package com.duoc.recetas.social.repository;

import com.duoc.recetas.social.model.Compartido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompartidoRepository extends JpaRepository<Compartido, Long> {

    // Historial de compartidos de una receta específica
    List<Compartido> findByRecetaIdOrderByFechaCompartidoDesc(Long recetaId);

    // Historial de compartidos de un usuario
    List<Compartido> findByCompartidoPorOrderByFechaCompartidoDesc(String username);

    // Total de veces que se compartió una receta
    long countByRecetaId(Long recetaId);

    // Total por red social para estadísticas
    @Query("SELECT c.redSocial, COUNT(c) FROM Compartido c WHERE c.recetaId = :recetaId GROUP BY c.redSocial")
    List<Object[]> contarPorRedSocial(@Param("recetaId") Long recetaId);
}
