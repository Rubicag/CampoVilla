package com.campovilla.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "cancha")
public class Cancha {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cancha")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_cancha")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TipoCancha tipoCancha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tamano")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private TamañoCancha tamanoCancha;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "ubicacion")
    private String ubicacion;

    @Column(name = "precio_hora")
    private java.math.BigDecimal precioHora;

    @Column(name = "estado")
    private String estado;

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public TipoCancha getTipoCancha() {
        return tipoCancha;
    }
    public void setTipoCancha(TipoCancha tipoCancha) {
        this.tipoCancha = tipoCancha;
    }
    public TamañoCancha getTamanoCancha() {
        return tamanoCancha;
    }
    public void setTamanoCancha(TamañoCancha tamanoCancha) {
        this.tamanoCancha = tamanoCancha;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getUbicacion() {
        return ubicacion;
    }
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }
    public java.math.BigDecimal getPrecioHora() {
        return precioHora;
    }
    public void setPrecioHora(java.math.BigDecimal precioHora) {
        this.precioHora = precioHora;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
