package com.campovilla.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "reserva")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Integer id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    @NotNull(message = "El usuario es obligatorio")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Usuario usuario;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cancha")
    @NotNull(message = "La cancha es obligatoria")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Cancha cancha;


    @Column(name = "nombre_invitado")
    @NotBlank(message = "El nombre del invitado es obligatorio")
    private String nombreInvitado;


    @Column(name = "correo_invitado")
    @NotBlank(message = "El correo del invitado es obligatorio")
    private String correoInvitado;

    @Column(name = "telefono_invitado")
    private String telefonoInvitado;


    @Column(name = "fecha_reserva")
    @NotNull(message = "La fecha de reserva es obligatoria")
    private java.sql.Date fechaReserva;


    @Column(name = "hora_inicio")
    @NotNull(message = "La hora de inicio es obligatoria")
    private java.sql.Time horaInicio;


    @Column(name = "hora_fin")
    @NotNull(message = "La hora de fin es obligatoria")
    private java.sql.Time horaFin;

    @Column(name = "estado")
    private String estado;

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    public Cancha getCancha() {
        return cancha;
    }
    public void setCancha(Cancha cancha) {
        this.cancha = cancha;
    }
    public String getNombreInvitado() {
        return nombreInvitado;
    }
    public void setNombreInvitado(String nombreInvitado) {
        this.nombreInvitado = nombreInvitado;
    }
    public String getCorreoInvitado() {
        return correoInvitado;
    }
    public void setCorreoInvitado(String correoInvitado) {
        this.correoInvitado = correoInvitado;
    }
    public String getTelefonoInvitado() {
        return telefonoInvitado;
    }
    public void setTelefonoInvitado(String telefonoInvitado) {
        this.telefonoInvitado = telefonoInvitado;
    }
    public java.sql.Date getFechaReserva() {
        return fechaReserva;
    }
    public void setFechaReserva(java.sql.Date fechaReserva) {
        this.fechaReserva = fechaReserva;
    }
    public java.sql.Time getHoraInicio() {
        return horaInicio;
    }
    public void setHoraInicio(java.sql.Time horaInicio) {
        this.horaInicio = horaInicio;
    }
    public java.sql.Time getHoraFin() {
        return horaFin;
    }
    public void setHoraFin(java.sql.Time horaFin) {
        this.horaFin = horaFin;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
