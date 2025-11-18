package com.campovilla.dto;

import java.time.LocalDateTime;

public class NotificacionWebSocket {
    
    private String tipo; // "NUEVA_RESERVA", "CANCELACION", "PAGO_CONFIRMADO", "RECORDATORIO"
    private String mensaje;
    private String titulo;
    private Integer idReserva;
    private Integer idUsuario;
    private LocalDateTime timestamp;
    private String prioridad; // "ALTA", "MEDIA", "BAJA"

    public NotificacionWebSocket() {
        this.timestamp = LocalDateTime.now();
    }

    public NotificacionWebSocket(String tipo, String titulo, String mensaje) {
        this.tipo = tipo;
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.timestamp = LocalDateTime.now();
        this.prioridad = "MEDIA";
    }

    // Builder pattern
    public static NotificacionWebSocketBuilder builder() {
        return new NotificacionWebSocketBuilder();
    }

    public static class NotificacionWebSocketBuilder {
        private NotificacionWebSocket notificacion = new NotificacionWebSocket();

        public NotificacionWebSocketBuilder tipo(String tipo) {
            notificacion.tipo = tipo;
            return this;
        }

        public NotificacionWebSocketBuilder mensaje(String mensaje) {
            notificacion.mensaje = mensaje;
            return this;
        }

        public NotificacionWebSocketBuilder titulo(String titulo) {
            notificacion.titulo = titulo;
            return this;
        }

        public NotificacionWebSocketBuilder idReserva(Integer idReserva) {
            notificacion.idReserva = idReserva;
            return this;
        }

        public NotificacionWebSocketBuilder idUsuario(Integer idUsuario) {
            notificacion.idUsuario = idUsuario;
            return this;
        }

        public NotificacionWebSocketBuilder prioridad(String prioridad) {
            notificacion.prioridad = prioridad;
            return this;
        }

        public NotificacionWebSocket build() {
            return notificacion;
        }
    }

    // Getters y Setters
    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(Integer idReserva) {
        this.idReserva = idReserva;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }
}
