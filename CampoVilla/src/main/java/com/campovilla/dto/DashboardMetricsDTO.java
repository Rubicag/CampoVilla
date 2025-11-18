package com.campovilla.dto;

import java.time.LocalDate;
import java.util.Map;

public class DashboardMetricsDTO {
    
    // Métricas generales
    private Long totalReservas;
    private Long reservasActivas;
    private Long reservasPendientes;
    private Long reservasCanceladas;
    private Long totalUsuarios;
    private Long usuariosActivos;
    private Long totalCanchas;
    private Long canchasDisponibles;
    
    // Métricas financieras
    private Double ingresosTotales;
    private Double ingresosMesActual;
    private Double ingresosDiaActual;
    private Double ingresosPendientes;
    
    // Métricas de ocupación
    private Double tasaOcupacion;
    private Double promedioReservasPorDia;
    
    // Canchas más populares
    private Map<String, Long> canchasMasReservadas;
    
    // Horarios más solicitados
    private Map<String, Long> horariosPico;
    
    // Tendencias
    private Map<LocalDate, Long> reservasPorDia;
    private Map<LocalDate, Double> ingresosPorDia;
    
    // Estado del sistema
    private String estadoSistema;
    private Integer alertasPendientes;

    // Constructores
    public DashboardMetricsDTO() {
        this.estadoSistema = "OPERATIVO";
        this.alertasPendientes = 0;
    }

    // Getters y Setters
    public Long getTotalReservas() {
        return totalReservas;
    }

    public void setTotalReservas(Long totalReservas) {
        this.totalReservas = totalReservas;
    }

    public Long getReservasActivas() {
        return reservasActivas;
    }

    public void setReservasActivas(Long reservasActivas) {
        this.reservasActivas = reservasActivas;
    }

    public Long getReservasPendientes() {
        return reservasPendientes;
    }

    public void setReservasPendientes(Long reservasPendientes) {
        this.reservasPendientes = reservasPendientes;
    }

    public Long getReservasCanceladas() {
        return reservasCanceladas;
    }

    public void setReservasCanceladas(Long reservasCanceladas) {
        this.reservasCanceladas = reservasCanceladas;
    }

    public Long getTotalUsuarios() {
        return totalUsuarios;
    }

    public void setTotalUsuarios(Long totalUsuarios) {
        this.totalUsuarios = totalUsuarios;
    }

    public Long getUsuariosActivos() {
        return usuariosActivos;
    }

    public void setUsuariosActivos(Long usuariosActivos) {
        this.usuariosActivos = usuariosActivos;
    }

    public Long getTotalCanchas() {
        return totalCanchas;
    }

    public void setTotalCanchas(Long totalCanchas) {
        this.totalCanchas = totalCanchas;
    }

    public Long getCanchasDisponibles() {
        return canchasDisponibles;
    }

    public void setCanchasDisponibles(Long canchasDisponibles) {
        this.canchasDisponibles = canchasDisponibles;
    }

    public Double getIngresosTotales() {
        return ingresosTotales;
    }

    public void setIngresosTotales(Double ingresosTotales) {
        this.ingresosTotales = ingresosTotales;
    }

    public Double getIngresosMesActual() {
        return ingresosMesActual;
    }

    public void setIngresosMesActual(Double ingresosMesActual) {
        this.ingresosMesActual = ingresosMesActual;
    }

    public Double getIngresosDiaActual() {
        return ingresosDiaActual;
    }

    public void setIngresosDiaActual(Double ingresosDiaActual) {
        this.ingresosDiaActual = ingresosDiaActual;
    }

    public Double getIngresosPendientes() {
        return ingresosPendientes;
    }

    public void setIngresosPendientes(Double ingresosPendientes) {
        this.ingresosPendientes = ingresosPendientes;
    }

    public Double getTasaOcupacion() {
        return tasaOcupacion;
    }

    public void setTasaOcupacion(Double tasaOcupacion) {
        this.tasaOcupacion = tasaOcupacion;
    }

    public Double getPromedioReservasPorDia() {
        return promedioReservasPorDia;
    }

    public void setPromedioReservasPorDia(Double promedioReservasPorDia) {
        this.promedioReservasPorDia = promedioReservasPorDia;
    }

    public Map<String, Long> getCanchasMasReservadas() {
        return canchasMasReservadas;
    }

    public void setCanchasMasReservadas(Map<String, Long> canchasMasReservadas) {
        this.canchasMasReservadas = canchasMasReservadas;
    }

    public Map<String, Long> getHorariosPico() {
        return horariosPico;
    }

    public void setHorariosPico(Map<String, Long> horariosPico) {
        this.horariosPico = horariosPico;
    }

    public Map<LocalDate, Long> getReservasPorDia() {
        return reservasPorDia;
    }

    public void setReservasPorDia(Map<LocalDate, Long> reservasPorDia) {
        this.reservasPorDia = reservasPorDia;
    }

    public Map<LocalDate, Double> getIngresosPorDia() {
        return ingresosPorDia;
    }

    public void setIngresosPorDia(Map<LocalDate, Double> ingresosPorDia) {
        this.ingresosPorDia = ingresosPorDia;
    }

    public String getEstadoSistema() {
        return estadoSistema;
    }

    public void setEstadoSistema(String estadoSistema) {
        this.estadoSistema = estadoSistema;
    }

    public Integer getAlertasPendientes() {
        return alertasPendientes;
    }

    public void setAlertasPendientes(Integer alertasPendientes) {
        this.alertasPendientes = alertasPendientes;
    }
}
