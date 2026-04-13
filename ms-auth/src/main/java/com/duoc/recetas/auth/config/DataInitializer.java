package com.duoc.recetas.auth.config;

import com.duoc.recetas.auth.model.Usuario;
import com.duoc.recetas.auth.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() > 0) return;

        crearUsuario("chef",  "chef123",  "USER");
        crearUsuario("maria", "maria456", "USER");
        crearUsuario("admin", "admin789", "ADMIN");
        crearUsuario("juan",  "juan321",  "USER");
        crearUsuario("sofia", "sofia654", "USER");

        // Reemplaza System.out por logger (SonarQube Maintainability)
        log.info("Usuarios iniciales creados correctamente.");
    }

    private void crearUsuario(String username, String password, String role) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(password));
        u.setRole(role);
        usuarioRepo.save(u);
    }
}