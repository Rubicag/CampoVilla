package com.campovilla.controller;

import com.campovilla.dto.DashboardMetricsDTO;
import com.campovilla.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;

@Controller
@RequestMapping("/dashboard")
@Tag(name = "Dashboard", description = "API para métricas y estadísticas del sistema")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * Vista del dashboard principal
     */
    @GetMapping
    public String index(Model model) {
        DashboardMetricsDTO metrics = dashboardService.obtenerMetricas();
        model.addAttribute("metrics", metrics);
        return "dashboard";
    }

    /**
     * API REST: Obtiene todas las métricas del dashboard
     */
    @GetMapping("/api/metrics")
    @ResponseBody
    @Operation(summary = "Obtener métricas del dashboard", 
               description = "Retorna todas las métricas y estadísticas del sistema")
    public ResponseEntity<DashboardMetricsDTO> obtenerMetricas() {
        DashboardMetricsDTO metrics = dashboardService.obtenerMetricas();
        return ResponseEntity.ok(metrics);
    }

    /**
     * API REST: Obtiene métricas por rango de fechas
     */
    @GetMapping("/api/metrics/rango")
    @ResponseBody
    @Operation(summary = "Obtener métricas por rango de fechas")
    public ResponseEntity<DashboardMetricsDTO> obtenerMetricasPorRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        
        DashboardMetricsDTO metrics = dashboardService.obtenerMetricasPorRango(inicio, fin);
        return ResponseEntity.ok(metrics);
    }
}
