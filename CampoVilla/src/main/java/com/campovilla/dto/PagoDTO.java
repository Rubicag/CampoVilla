package com.campovilla.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class PagoDTO {
    
    private Integer id;

    @NotNull(message = "El ID de la reserva es obligatorio")
    private Integer idReserva;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El monto debe ser mayor a 0")
    private Double monto;

    @NotBlank(message = "El método de pago es obligatorio")
    @Pattern(regexp = "Efectivo|Tarjeta|Transferencia|MercadoPago|Yape|Plin", 
             message = "Método de pago inválido")
    private String metodoPago;

    @NotNull(message = "La fecha de pago es obligatoria")
    private LocalDateTime fechaPago;

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "Pendiente|Completado|Fallido|Reembolsado", message = "Estado inválido")
    private String estado;

    private String transaccionId;
    private String comprobante;
    
    // Campos adicionales para respuestas
    private String nombreUsuario;
    private String nombreCancha;

    // Constructores
    public PagoDTO() {
    }

    public PagoDTO(Integer id, Integer idReserva, Double monto, String metodoPago, 
                   LocalDateTime fechaPago, String estado) {
        this.id = id;
        this.idReserva = idReserva;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.fechaPago = fechaPago;
        this.estado = estado;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(Integer idReserva) {
        this.idReserva = idReserva;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getTransaccionId() {
        return transaccionId;
    }

    public void setTransaccionId(String transaccionId) {
        this.transaccionId = transaccionId;
    }

    public String getComprobante() {
        return comprobante;
    }

    public void setComprobante(String comprobante) {
        this.comprobante = comprobante;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public void setNombreCancha(String nombreCancha) {
        this.nombreCancha = nombreCancha;
    }
}
