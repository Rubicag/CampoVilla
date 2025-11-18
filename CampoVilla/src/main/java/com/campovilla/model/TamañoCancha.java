package com.campovilla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tamano_cancha")
public class TamañoCancha {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tamano")
    private Integer id;

    @Column(name = "descripcion")
    private String descripcion;

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
