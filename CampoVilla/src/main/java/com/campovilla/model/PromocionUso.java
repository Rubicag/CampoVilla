package com.campovilla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "promocion_uso")
public class PromocionUso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_promocion", nullable = false)
    private Promocion promocion;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_reserva")
    private Reserva reserva;

    @Column(name = "fecha_uso", nullable = false)
    private java.time.LocalDateTime fechaUso;

    @Column(name = "monto_descuento", nullable = false)
    private Double montoDescuento;

    @PrePersist
    protected void onCreate() {
        fechaUso = java.time.LocalDateTime.now();
    }

    // Constructores
    public PromocionUso() {
    }

    public PromocionUso(Promocion promocion, Usuario usuario, Double montoDescuento) {
        this.promocion = promocion;
        this.usuario = usuario;
        this.montoDescuento = montoDescuento;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Promocion getPromocion() {
        return promocion;
    }

    public void setPromocion(Promocion promocion) {
        this.promocion = promocion;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    public java.time.LocalDateTime getFechaUso() {
        return fechaUso;
    }

    public void setFechaUso(java.time.LocalDateTime fechaUso) {
        this.fechaUso = fechaUso;
    }

    public Double getMontoDescuento() {
        return montoDescuento;
    }

    public void setMontoDescuento(Double montoDescuento) {
        this.montoDescuento = montoDescuento;
    }
}
