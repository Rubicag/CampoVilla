package com.campovilla.controller;

import com.campovilla.model.Reserva;
import com.campovilla.service.NotificacionService;
import com.campovilla.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/reserva")
public class ReservaController {
    @Autowired
    private ReservaService reservaService;
    
    @Autowired
    private NotificacionService notificacionService;

    // Vista principal
    @GetMapping
    public String index(Model model) {
        model.addAttribute("reservas", reservaService.findAll());
        return "reserva";
    }

    // API REST: obtener todas las reservas con paginación
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<?> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        // Si no se pide paginación (size muy grande o -1), devolver todas
        if (size >= 1000 || size == -1) {
            return ResponseEntity.ok(reservaService.findAll());
        }
        
        Sort.Direction direction = sortDir.equalsIgnoreCase("ASC") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<Reserva> reservaPage = reservaService.findAllPaginated(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("reservas", reservaPage.getContent());
        response.put("currentPage", reservaPage.getNumber());
        response.put("totalItems", reservaPage.getTotalElements());
        response.put("totalPages", reservaPage.getTotalPages());
        response.put("pageSize", reservaPage.getSize());
        
        return ResponseEntity.ok(response);
    }

    // API REST: obtener una reserva por id
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Reserva> getById(@PathVariable Integer id) {
        Reserva reserva = reservaService.findByIdOrThrow(id);
        return ResponseEntity.ok(reserva);
    }

    // API REST: crear una reserva con validación
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<?> create(@Valid @RequestBody Reserva reserva) {
        try {
            Reserva nuevaReserva = reservaService.crearReserva(reserva);
            
            // Enviar notificación de confirmación
            try {
                if (nuevaReserva.getEstado() != null && nuevaReserva.getEstado().contains("Confirmad")) {
                    notificacionService.enviarNotificacionConfirmacionReserva(nuevaReserva);
                } else {
                    notificacionService.enviarNotificacionPagoPendiente(nuevaReserva);
                }
            } catch (Exception e) {
                System.err.println("Error al enviar notificación: " + e.getMessage());
            }
            
            return ResponseEntity.ok(nuevaReserva);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // API REST: obtener reservas por usuario con paginación
    @GetMapping("/api/usuario/{idUsuario}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getByUsuario(
            @PathVariable Integer idUsuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fechaReserva"));
        Page<Reserva> reservaPage = reservaService.findByUsuarioPaginated(idUsuario, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("reservas", reservaPage.getContent());
        response.put("currentPage", reservaPage.getNumber());
        response.put("totalItems", reservaPage.getTotalElements());
        response.put("totalPages", reservaPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    // API REST: obtener reservas por cancha con paginación
    @GetMapping("/api/cancha/{idCancha}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getByCancha(
            @PathVariable Integer idCancha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fechaReserva"));
        Page<Reserva> reservaPage = reservaService.findByCanchaPaginated(idCancha, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("reservas", reservaPage.getContent());
        response.put("currentPage", reservaPage.getNumber());
        response.put("totalItems", reservaPage.getTotalElements());
        response.put("totalPages", reservaPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    // API REST: actualizar una reserva
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<?> update(@PathVariable Integer id, @Valid @RequestBody Reserva reserva) {
        reserva.setId(id);
        Reserva reservaActualizada = reservaService.save(reserva);
        return ResponseEntity.ok(reservaActualizada);
    }
    
    // API REST: cancelar una reserva
    @PostMapping("/api/{id}/cancelar")
    @ResponseBody
    public ResponseEntity<?> cancelar(
            @PathVariable Integer id,
            @RequestParam(required = false) String motivo) {
        
        Reserva reservaCancelada = reservaService.cancelarReserva(id, motivo);
        
        // Enviar notificación de cancelación
        try {
            notificacionService.enviarNotificacionCancelacion(reservaCancelada);
        } catch (Exception e) {
            System.err.println("Error al enviar notificación de cancelación: " + e.getMessage());
        }
        
        return ResponseEntity.ok(reservaCancelada);
    }

    // API REST: eliminar una reserva
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        reservaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
