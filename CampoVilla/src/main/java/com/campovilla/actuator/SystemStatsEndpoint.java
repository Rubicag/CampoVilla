package com.campovilla.actuator;

import com.campovilla.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Endpoint personalizado de Actuator para estadísticas del sistema
 * 
 * Accesible en: /actuator/systemstats
 */
@Component
@Endpoint(id = "systemstats")
public class SystemStatsEndpoint {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CanchaRepository canchaRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @ReadOperation
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();

        // Estadísticas generales
        stats.put("totalReservas", reservaRepository.count());
        stats.put("totalUsuarios", usuarioRepository.count());
        stats.put("totalCanchas", canchaRepository.count());
        stats.put("totalPagos", pagoRepository.count());

        // Usuarios (todos son considerados activos)
        stats.put("totalUsuarios", usuarioRepository.count());
        stats.put("usuariosActivos", usuarioRepository.count());

        // Reservas por estado
        Map<String, Long> reservasPorEstado = new HashMap<>();
        reservasPorEstado.put("pendientes", reservaRepository.countByEstado("Pendiente"));
        reservasPorEstado.put("confirmadas", reservaRepository.countByEstado("Confirmada"));
        reservasPorEstado.put("completadas", reservaRepository.countByEstado("Completada"));
        reservasPorEstado.put("canceladas", reservaRepository.countByEstado("Cancelada"));
        stats.put("reservasPorEstado", reservasPorEstado);

        // Canchas por estado
        Map<String, Long> canchasPorEstado = new HashMap<>();
        canchasPorEstado.put("disponibles", canchaRepository.countByEstado("Disponible"));
        canchasPorEstado.put("enMantenimiento", canchaRepository.countByEstado("Mantenimiento"));
        stats.put("canchasPorEstado", canchasPorEstado);

        // Ingresos totales
        Double ingresosTotales = pagoRepository.findAll().stream()
                .filter(p -> "Completado".equals(p.getEstado()))
                .mapToDouble(p -> p.getMonto() != null ? p.getMonto().doubleValue() : 0.0)
                .sum();
        stats.put("ingresosTotales", Math.round(ingresosTotales * 100.0) / 100.0);

        // Fecha de última actualización
        stats.put("timestamp", LocalDateTime.now().toString());

        return stats;
    }
}
