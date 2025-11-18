package com.campovilla.controller;

import com.campovilla.model.Notificacion;
import com.campovilla.model.Usuario;
import com.campovilla.service.NotificacionService;
import com.campovilla.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/notificacion")
public class NotificacionController {
    
    @Autowired
    private NotificacionService notificacionService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    /**
     * Obtener notificaciones del usuario autenticado
     */
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<Notificacion>> obtenerNotificaciones(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }
            
            Usuario usuario = usuarioService.findByCorreo(authentication.getName()).orElse(null);
            if (usuario == null) {
                return ResponseEntity.notFound().build();
            }
            
            List<Notificacion> notificaciones = notificacionService.obtenerNotificacionesUsuario(usuario);
            return ResponseEntity.ok(notificaciones);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Obtener notificaciones no leídas
     */
    @GetMapping("/api/no-leidas")
    @ResponseBody
    public ResponseEntity<List<Notificacion>> obtenerNotificacionesNoLeidas(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }
            
            Usuario usuario = usuarioService.findByCorreo(authentication.getName()).orElse(null);
            if (usuario == null) {
                return ResponseEntity.notFound().build();
            }
            
            List<Notificacion> notificaciones = notificacionService.obtenerNotificacionesNoLeidas(usuario);
            return ResponseEntity.ok(notificaciones);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Contar notificaciones no leídas
     */
    @GetMapping("/api/count-no-leidas")
    @ResponseBody
    public ResponseEntity<Map<String, Long>> contarNotificacionesNoLeidas(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }
            
            Usuario usuario = usuarioService.findByCorreo(authentication.getName()).orElse(null);
            if (usuario == null) {
                return ResponseEntity.notFound().build();
            }
            
            Long count = notificacionService.contarNotificacionesNoLeidas(usuario);
            Map<String, Long> response = new HashMap<>();
            response.put("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Marcar notificación como leída
     */
    @PutMapping("/api/{id}/marcar-leida")
    @ResponseBody
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Integer id) {
        try {
            notificacionService.marcarComoLeida(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Marcar todas como leídas
     */
    @PutMapping("/api/marcar-todas-leidas")
    @ResponseBody
    public ResponseEntity<Void> marcarTodasComoLeidas(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }
            
            Usuario usuario = usuarioService.findByCorreo(authentication.getName()).orElse(null);
            if (usuario == null) {
                return ResponseEntity.notFound().build();
            }
            
            notificacionService.marcarTodasComoLeidas(usuario);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
