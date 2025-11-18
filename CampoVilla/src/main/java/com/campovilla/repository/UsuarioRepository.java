package com.campovilla.repository;

import com.campovilla.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreo(String correo);
    
    // Alias para compatibilidad con AuthService
    default Optional<Usuario> findByEmail(String email) {
        return findByCorreo(email);
    }
    
    // Queries para métricas del dashboard
    // Nota: Usuario no tiene campo 'activo', se cuentan todos los usuarios
}
