package com.campovilla.service;

import com.campovilla.dto.AuthRequestDTO;
import com.campovilla.dto.AuthResponseDTO;
import com.campovilla.dto.UsuarioDTO;
import com.campovilla.exception.BusinessException;
import com.campovilla.model.Usuario;
import com.campovilla.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de autenticación para SPA/API REST
 */
@Service
@Transactional
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private com.campovilla.repository.RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Registra un nuevo usuario
     */
    public AuthResponseDTO register(UsuarioDTO request) {
        // Verificar si el email ya existe
        if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BusinessException("El email ya está registrado");
        }

        // Buscar o crear rol
        String nombreRol = request.getRol() != null ? request.getRol() : "USER";
        com.campovilla.model.Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseGet(() -> {
                    com.campovilla.model.Rol nuevoRol = new com.campovilla.model.Rol();
                    nuevoRol.setNombre(nombreRol);
                    return rolRepository.save(nuevoRol);
                });

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setCorreo(request.getEmail());
        usuario.setContrasena(passwordEncoder.encode(request.getPassword()));
        usuario.setTelefono(request.getTelefono());
        usuario.setRol(rol);
        usuario.setFechaRegistro(new java.sql.Timestamp(System.currentTimeMillis()));

        usuarioRepository.save(usuario);

        // Generar tokens
        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getCorreo());
        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // Crear respuesta
        AuthResponseDTO response = new AuthResponseDTO(
                jwtToken,
                refreshToken,
                jwtService.getExpirationTime()
        );
        response.setEmail(usuario.getCorreo());
        response.setNombre(usuario.getNombre());
        response.setRol(usuario.getRol() != null ? usuario.getRol().getNombre() : null);

        return response;
    }

    /**
     * Autentica un usuario existente
     */
    public AuthResponseDTO authenticate(AuthRequestDTO request) {
        // Autenticar con Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Buscar usuario
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Usuario no encontrado"));

        // Generar tokens
        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getCorreo());
        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // Crear respuesta
        AuthResponseDTO response = new AuthResponseDTO(
                jwtToken,
                refreshToken,
                jwtService.getExpirationTime()
        );
        response.setEmail(usuario.getCorreo());
        response.setNombre(usuario.getNombre());
        response.setRol(usuario.getRol() != null ? usuario.getRol().getNombre() : null);

        return response;
    }

    /**
     * Refresca el token de acceso usando el refresh token
     */
    public AuthResponseDTO refreshToken(String refreshToken) {
        // Extraer email del refresh token
        String userEmail = jwtService.extractUsername(refreshToken);

        if (userEmail == null) {
            throw new BusinessException("Refresh token inválido");
        }

        // Cargar usuario
        UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

        // Validar refresh token
        if (!jwtService.isTokenValid(refreshToken, userDetails)) {
            throw new BusinessException("Refresh token expirado o inválido");
        }

        // Generar nuevo access token
        String newAccessToken = jwtService.generateToken(userDetails);

        // Buscar usuario para datos adicionales
        Usuario usuario = usuarioRepository.findByEmail(userEmail)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado"));

        // Crear respuesta
        AuthResponseDTO response = new AuthResponseDTO(
                newAccessToken,
                refreshToken,
                jwtService.getExpirationTime()
        );
        response.setEmail(usuario.getCorreo());
        response.setNombre(usuario.getNombre());
        response.setRol(usuario.getRol() != null ? usuario.getRol().getNombre() : null);

        return response;
    }
}
