package com.duoc.recetas.auth.repository;

import com.duoc.recetas.auth.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;


@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca solo usuarios ACTIVOS (previene login con cuentas deshabilitadas)
    Optional<Usuario> findByUsernameAndActivoTrue(String username);

    // Para validar si un username ya existe (usado en registro)
    boolean existsByUsername(String username);
}
