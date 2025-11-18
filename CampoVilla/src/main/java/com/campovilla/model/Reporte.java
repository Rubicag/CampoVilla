
package com.campovilla.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
public class Reporte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reporte")
    private Long idReporte;

    @ManyToOne
    @JoinColumn(name = "id_reserva")
    private Reserva reserva;

    private String descripcion;

    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;

    // getters y setters
    public Long getIdReporte() {
        return idReporte;
    }
    public void setIdReporte(Long idReporte) {
        this.idReporte = idReporte;
    }
    public Reserva getReserva() {
        return reserva;
    }
    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public Date getFecha() {
        return fecha;
    }
    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }
}
