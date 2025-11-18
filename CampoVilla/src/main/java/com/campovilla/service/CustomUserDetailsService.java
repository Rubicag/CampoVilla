package com.campovilla.service;

import com.campovilla.model.Usuario;
import com.campovilla.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("🔍 Intento de autenticación para usuario: {}", username);
        
        Usuario usuario = usuarioRepository.findByCorreo(username)
            .orElseThrow(() -> {
                log.error("❌ Usuario no encontrado en base de datos: {}", username);
                return new UsernameNotFoundException("Usuario no encontrado: " + username);
            });
        
        // Obtener el ID del rol antes de salir de la transacción
        Integer rolId = usuario.getRol() != null ? usuario.getRol().getId() : null;
        String rolNombre = usuario.getRol() != null ? usuario.getRol().getNombre() : "USER";
        
        log.info("✅ Usuario encontrado - ID: {}, Nombre: {}, Rol: {}", 
            usuario.getId(), usuario.getNombre(), rolNombre);
        log.debug("🔐 Hash BCrypt en BD: {}", usuario.getContrasena().substring(0, Math.min(30, usuario.getContrasena().length())));
        
        String[] roles = rolId != null && rolId == 1 
            ? new String[]{"ADMIN", "USER"} 
            : new String[]{"USER"};
        
        log.debug("👤 Roles asignados: {}", String.join(", ", roles));
        
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getContrasena())
                .roles(roles)
                .build();
    }
}
