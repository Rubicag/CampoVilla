package com.campovilla.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "pago")
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reserva")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Reserva reserva;

    @Column(name = "monto")
    private java.math.BigDecimal monto;

    @Column(name = "metodo_pago")
    private String metodoPago;

    @Column(name = "fecha_pago")
    private java.sql.Timestamp fechaPago;

    @Column(name = "estado")
    private String estado;

    @Column(name = "transaccion_id")
    private String transaccionId;

    @Column(name = "comprobante")
    private String comprobante;

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public Reserva getReserva() {
        return reserva;
    }
    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }
    public java.math.BigDecimal getMonto() {
        return monto;
    }
    public void setMonto(java.math.BigDecimal monto) {
        this.monto = monto;
    }
    public String getMetodoPago() {
        return metodoPago;
    }
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }
    public java.sql.Timestamp getFechaPago() {
        return fechaPago;
    }
    public void setFechaPago(java.sql.Timestamp fechaPago) {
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
}
