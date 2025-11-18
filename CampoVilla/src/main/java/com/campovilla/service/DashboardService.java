package com.campovilla.service;

import com.campovilla.dto.DashboardMetricsDTO;
import com.campovilla.repository.CanchaRepository;
import com.campovilla.repository.PagoRepository;
import com.campovilla.repository.ReservaRepository;
import com.campovilla.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CanchaRepository canchaRepository;

    @Autowired
    private PagoRepository pagoRepository;

    /**
     * Obtiene todas las métricas del dashboard
     */
    public DashboardMetricsDTO obtenerMetricas() {
        DashboardMetricsDTO metrics = new DashboardMetricsDTO();

        // Métricas de reservas
        metrics.setTotalReservas(reservaRepository.count());
        metrics.setReservasActivas(reservaRepository.countByEstado("Confirmada"));
        metrics.setReservasPendientes(reservaRepository.countByEstado("Pendiente"));
        metrics.setReservasCanceladas(reservaRepository.countByEstado("Cancelada"));

        // Métricas de usuarios
        metrics.setTotalUsuarios(usuarioRepository.count());
        metrics.setUsuariosActivos(usuarioRepository.count()); // Todos los usuarios son considerados activos

        // Métricas de canchas
        metrics.setTotalCanchas(canchaRepository.count());
        metrics.setCanchasDisponibles(canchaRepository.countByEstado("Disponible"));

        // Métricas financieras
        metrics.setIngresosTotales(calcularIngresosTotales());
        metrics.setIngresosMesActual(calcularIngresosMesActual());
        metrics.setIngresosDiaActual(calcularIngresosDiaActual());
        metrics.setIngresosPendientes(calcularIngresosPendientes());

        // Tasa de ocupación
        metrics.setTasaOcupacion(calcularTasaOcupacion());

        // Promedio de reservas por día
        metrics.setPromedioReservasPorDia(calcularPromedioReservasPorDia());

        // Canchas más reservadas (últimos 30 días)
        metrics.setCanchasMasReservadas(obtenerCanchasMasReservadas());

        // Horarios pico
        metrics.setHorariosPico(obtenerHorariosPico());

        // Tendencias
        metrics.setReservasPorDia(obtenerReservasPorDia(30));
        metrics.setIngresosPorDia(obtenerIngresosPorDia(30));

        return metrics;
    }

    private Double calcularIngresosTotales() {
        return pagoRepository.sumMontoByEstado("Completado").orElse(0.0);
    }

    private Double calcularIngresosMesActual() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return pagoRepository.sumMontoByEstadoAndFechaPagoAfter("Completado", inicioMes).orElse(0.0);
    }

    private Double calcularIngresosDiaActual() {
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        return pagoRepository.sumMontoByEstadoAndFechaPagoAfter("Completado", inicioDia).orElse(0.0);
    }

    private Double calcularIngresosPendientes() {
        return pagoRepository.sumMontoByEstado("Pendiente").orElse(0.0);
    }

    private Double calcularTasaOcupacion() {
        Long totalCanchas = canchaRepository.count();
        Long reservasActivas = reservaRepository.countByEstado("Confirmada");
        
        if (totalCanchas == 0) return 0.0;
        
        // Cálculo simplificado: (reservas activas / total canchas) * 100
        // En producción, considerar horarios disponibles vs ocupados
        return (reservasActivas.doubleValue() / totalCanchas.doubleValue()) * 100;
    }

    private Double calcularPromedioReservasPorDia() {
        LocalDateTime hace30Dias = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
        Long reservasUltimos30Dias = reservaRepository.countByFechaReservaAfter(
                java.sql.Date.valueOf(hace30Dias.toLocalDate())
        );
        
        return reservasUltimos30Dias / 30.0;
    }

    private Map<String, Long> obtenerCanchasMasReservadas() {
        // Implementación simplificada - en producción usar query nativa
        return reservaRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCancha().getNombre(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    private Map<String, Long> obtenerHorariosPico() {
        // Agrupar reservas por hora de inicio
        return reservaRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        r -> r.getHoraInicio().toString().substring(0, 2) + ":00",
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    private Map<LocalDate, Long> obtenerReservasPorDia(int dias) {
        Map<LocalDate, Long> reservasPorDia = new LinkedHashMap<>();
        LocalDate hoy = LocalDate.now();
        
        for (int i = dias - 1; i >= 0; i--) {
            LocalDate fecha = hoy.minusDays(i);
            Long count = reservaRepository.countByFechaReserva(java.sql.Date.valueOf(fecha));
            reservasPorDia.put(fecha, count);
        }
        
        return reservasPorDia;
    }

    private Map<LocalDate, Double> obtenerIngresosPorDia(int dias) {
        Map<LocalDate, Double> ingresosPorDia = new LinkedHashMap<>();
        LocalDate hoy = LocalDate.now();
        
        for (int i = dias - 1; i >= 0; i--) {
            LocalDate fecha = hoy.minusDays(i);
            LocalDateTime inicio = fecha.atStartOfDay();
            LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
            
            Double ingresos = pagoRepository.sumMontoByEstadoAndFechaPagoBetween(
                    "Completado", inicio, fin
            ).orElse(0.0);
            
            ingresosPorDia.put(fecha, ingresos);
        }
        
        return ingresosPorDia;
    }

    /**
     * Obtiene métricas por rango de fechas personalizado
     */
    public DashboardMetricsDTO obtenerMetricasPorRango(LocalDate inicio, LocalDate fin) {
        DashboardMetricsDTO metrics = new DashboardMetricsDTO();
        
        java.sql.Date sqlInicio = java.sql.Date.valueOf(inicio);
        java.sql.Date sqlFin = java.sql.Date.valueOf(fin);
        
        metrics.setTotalReservas(reservaRepository.countByFechaReservaBetween(sqlInicio, sqlFin));
        
        Long diasEnRango = ChronoUnit.DAYS.between(inicio, fin) + 1;
        metrics.setPromedioReservasPorDia(metrics.getTotalReservas() / diasEnRango.doubleValue());
        
        LocalDateTime inicioDateTime = inicio.atStartOfDay();
        LocalDateTime finDateTime = fin.plusDays(1).atStartOfDay();
        
        metrics.setIngresosTotales(pagoRepository.sumMontoByEstadoAndFechaPagoBetween(
                "Completado", inicioDateTime, finDateTime
        ).orElse(0.0));
        
        return metrics;
    }
}
