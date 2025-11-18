package com.campovilla.controller;

import com.campovilla.dto.ResenaDTO;
import com.campovilla.service.ResenaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resenas")
@Tag(name = "Reseñas", description = "API para gestión de reseñas y calificaciones")
public class ResenaController {

    @Autowired
    private ResenaService resenaService;

    @PostMapping
    @Operation(summary = "Crear una nueva reseña")
    public ResponseEntity<ResenaDTO> crearResena(@Valid @RequestBody ResenaDTO resenaDTO) {
        ResenaDTO creada = resenaService.crearResena(resenaDTO);
        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }

    @GetMapping("/cancha/{idCancha}")
    @Operation(summary = "Obtener reseñas aprobadas de una cancha")
    public ResponseEntity<Map<String, Object>> obtenerResenasPorCancha(
            @PathVariable Integer idCancha,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fechaCreacion") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ResenaDTO> resenas = resenaService.obtenerResenasPorCancha(idCancha, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("resenas", resenas.getContent());
        response.put("currentPage", resenas.getNumber());
        response.put("totalItems", resenas.getTotalElements());
        response.put("totalPages", resenas.getTotalPages());
        response.put("pageSize", resenas.getSize());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/usuario/{idUsuario}")
    @Operation(summary = "Obtener reseñas de un usuario")
    public ResponseEntity<Map<String, Object>> obtenerResenasPorUsuario(
            @PathVariable Integer idUsuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaCreacion").descending());
        Page<ResenaDTO> resenas = resenaService.obtenerResenasPorUsuario(idUsuario, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("resenas", resenas.getContent());
        response.put("currentPage", resenas.getNumber());
        response.put("totalItems", resenas.getTotalElements());
        response.put("totalPages", resenas.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener reseñas pendientes de aprobación (ADMIN)")
    public ResponseEntity<Map<String, Object>> obtenerResenasPendientes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaCreacion").ascending());
        Page<ResenaDTO> resenas = resenaService.obtenerResenasPendientes(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("resenas", resenas.getContent());
        response.put("totalPendientes", resenas.getTotalElements());
        response.put("currentPage", resenas.getNumber());
        response.put("totalPages", resenas.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Aprobar una reseña (ADMIN)")
    public ResponseEntity<ResenaDTO> aprobarResena(@PathVariable Integer id) {
        ResenaDTO aprobada = resenaService.aprobarResena(id);
        return ResponseEntity.ok(aprobada);
    }

    @PostMapping("/{id}/reportar")
    @Operation(summary = "Reportar una reseña inapropiada")
    public ResponseEntity<ResenaDTO> reportarResena(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        String motivo = body.get("motivo");
        ResenaDTO reportada = resenaService.reportarResena(id, motivo);
        return ResponseEntity.ok(reportada);
    }

    @PostMapping("/{id}/responder")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Responder a una reseña (ADMIN/PROPIETARIO)")
    public ResponseEntity<ResenaDTO> responderResena(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        String respuesta = body.get("respuesta");
        ResenaDTO respondida = resenaService.responderResena(id, respuesta);
        return ResponseEntity.ok(respondida);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar una reseña (ADMIN)")
    public ResponseEntity<Map<String, String>> desactivarResena(@PathVariable Integer id) {
        resenaService.desactivarResena(id);
        return ResponseEntity.ok(Map.of("mensaje", "Reseña desactivada exitosamente"));
    }

    @GetMapping("/estadisticas/cancha/{idCancha}")
    @Operation(summary = "Obtener estadísticas de calificación de una cancha")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticasCancha(@PathVariable Integer idCancha) {
        Map<String, Object> estadisticas = resenaService.obtenerEstadisticasCancha(idCancha);
        return ResponseEntity.ok(estadisticas);
    }

    @GetMapping("/top-canchas")
    @Operation(summary = "Obtener top canchas mejor calificadas")
    public ResponseEntity<List<Map<String, Object>>> obtenerTopCanchas(
            @RequestParam(defaultValue = "5") int limite) {
        List<Map<String, Object>> topCanchas = resenaService.obtenerTopCanchas(limite);
        return ResponseEntity.ok(topCanchas);
    }
}
