package com.campovilla.controller;

import com.campovilla.dto.PromocionDTO;
import com.campovilla.service.PromocionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/promociones")
@Tag(name = "Promociones", description = "API para gestión de promociones y descuentos")
public class PromocionController {

    @Autowired
    private PromocionService promocionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear una nueva promoción (ADMIN)")
    public ResponseEntity<PromocionDTO> crearPromocion(@Valid @RequestBody PromocionDTO promocionDTO) {
        PromocionDTO creada = promocionService.crearPromocion(promocionDTO);
        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Obtener todas las promociones activas")
    public ResponseEntity<Map<String, Object>> obtenerPromocionesActivas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "prioridad") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<PromocionDTO> promociones = promocionService.obtenerPromocionesActivas(pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("promociones", promociones.getContent());
        response.put("currentPage", promociones.getNumber());
        response.put("totalItems", promociones.getTotalElements());
        response.put("totalPages", promociones.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una promoción por ID")
    public ResponseEntity<PromocionDTO> obtenerPromocionPorId(@PathVariable Integer id) {
        PromocionDTO promocion = promocionService.obtenerPromocionPorId(id);
        return ResponseEntity.ok(promocion);
    }

    @GetMapping("/validar-codigo/{codigo}")
    @Operation(summary = "Validar un código promocional")
    public ResponseEntity<PromocionDTO> validarCodigoPromocional(@PathVariable String codigo) {
        PromocionDTO promocion = promocionService.validarCodigoPromocional(codigo);
        return ResponseEntity.ok(promocion);
    }

    @GetMapping("/aplicables")
    @Operation(summary = "Obtener promociones aplicables para una reserva")
    public ResponseEntity<List<PromocionDTO>> obtenerPromocionesAplicables(
            @RequestParam Integer idCancha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) String horaReserva,
            @RequestParam Double monto) {

        List<PromocionDTO> promociones = promocionService.obtenerPromocionesAplicables(
                idCancha, fecha, horaReserva, monto);
        return ResponseEntity.ok(promociones);
    }

    @PostMapping("/calcular-descuento")
    @Operation(summary = "Calcular el mejor descuento para una reserva")
    public ResponseEntity<Map<String, Object>> calcularMejorDescuento(
            @RequestBody Map<String, Object> request) {

        Integer idCancha = (Integer) request.get("idCancha");
        LocalDate fecha = LocalDate.parse((String) request.get("fecha"));
        String horaReserva = (String) request.get("horaReserva");
        Double monto = ((Number) request.get("monto")).doubleValue();
        String codigoPromocional = (String) request.get("codigoPromocional");

        Map<String, Object> resultado = promocionService.calcularMejorDescuento(
                idCancha, fecha, horaReserva, monto, codigoPromocional);
        
        return ResponseEntity.ok(resultado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar una promoción (ADMIN)")
    public ResponseEntity<PromocionDTO> actualizarPromocion(
            @PathVariable Integer id,
            @Valid @RequestBody PromocionDTO promocionDTO) {
        PromocionDTO actualizada = promocionService.actualizarPromocion(id, promocionDTO);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar una promoción (ADMIN)")
    public ResponseEntity<Map<String, String>> desactivarPromocion(@PathVariable Integer id) {
        promocionService.desactivarPromocion(id);
        return ResponseEntity.ok(Map.of("mensaje", "Promoción desactivada exitosamente"));
    }

    @PostMapping("/{id}/registrar-uso")
    @Operation(summary = "Registrar uso de una promoción (interno)")
    public ResponseEntity<Map<String, String>> registrarUsoPromocion(@PathVariable Integer id) {
        promocionService.registrarUsoPromocion(id);
        return ResponseEntity.ok(Map.of("mensaje", "Uso registrado exitosamente"));
    }
}
