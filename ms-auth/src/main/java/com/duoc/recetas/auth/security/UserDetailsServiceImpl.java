package com.duoc.recetas.auth.security;

import com.duoc.recetas.auth.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepo;

    // Constructor injection — elimina field injection (SonarQube S6813)
    public UserDetailsServiceImpl(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Solo autentica usuarios activos
        var usuario = usuarioRepo.findByUsernameAndActivoTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));

        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword()) // ya hasheado con BCrypt
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRole())))
                .build();
    }
}