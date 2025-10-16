package com.campovilla.model;

import javax.persistence.*;

@Entity
public class Cancha {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String tipo;
    private String tamano;
    // getters y setters
}
