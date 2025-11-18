package com.campovilla.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "promocion")
public class Promocion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, length = 20)
    private String tipo; // "DESCUENTO_PORCENTAJE", "DESCUENTO_FIJO", "2X1", "HORAS_GRATIS"

    @Column(name = "descuento_porcentaje")
    private Double descuentoPorcentaje; // Ej: 20.0 para 20%

    @Column(name = "descuento_fijo")
    private Double descuentoFijo; // Monto fijo de descuento

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "hora_inicio")
    private String horaInicio; // Ej: "18:00" para horarios específicos

    @Column(name = "hora_fin")
    private String horaFin; // Ej: "20:00"

    @Column(name = "dias_semana")
    private String diasSemana; // Ej: "1,2,3,4,5" (Lun-Vie) o "6,7" (Sáb-Dom)

    @ManyToOne
    @JoinColumn(name = "id_cancha")
    private Cancha cancha; // null = aplica a todas

    @Column(name = "tipo_cancha")
    private String tipoCancha; // "Fútbol", "Vóley", null = todas

    @Column(name = "monto_minimo")
    private Double montoMinimo; // Monto mínimo para aplicar

    @Column(name = "usos_maximos")
    private Integer usosMaximos; // Límite de usos totales

    @Column(name = "usos_por_usuario")
    private Integer usosPorUsuario = 1; // Límite por usuario

    @Column(name = "usos_actuales")
    private Integer usosActuales = 0;

    @Column(nullable = false)
    private Boolean activa = true;

    @Column(name = "codigo_promocional", unique = true, length = 50)
    private String codigoPromocional; // Ej: "VERANO2025"

    @Column(name = "requiere_codigo")
    private Boolean requiereCodigo = false;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "creado_por")
    private String creadoPor;

    @Column(name = "prioridad")
    private Integer prioridad = 1; // Para orden de aplicación

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }

    // Constructores
    public Promocion() {
    }

    public Promocion(String nombre, String tipo, LocalDate fechaInicio, LocalDate fechaFin) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    // Métodos de utilidad
    public boolean estaVigente() {
        LocalDate hoy = LocalDate.now();
        return activa && 
               (hoy.isEqual(fechaInicio) || hoy.isAfter(fechaInicio)) && 
               (hoy.isEqual(fechaFin) || hoy.isBefore(fechaFin));
    }

    public boolean puedeUsarse() {
        return estaVigente() && 
               (usosMaximos == null || usosActuales < usosMaximos);
    }

    public Double calcularDescuento(Double montoOriginal) {
        if (!puedeUsarse()) return 0.0;
        if (montoMinimo != null && montoOriginal < montoMinimo) return 0.0;

        switch (tipo) {
            case "DESCUENTO_PORCENTAJE":
                return montoOriginal * (descuentoPorcentaje / 100.0);
            case "DESCUENTO_FIJO":
                return Math.min(descuentoFijo, montoOriginal);
            default:
                return 0.0;
        }
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Double getDescuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public void setDescuentoPorcentaje(Double descuentoPorcentaje) {
        this.descuentoPorcentaje = descuentoPorcentaje;
    }

    public Double getDescuentoFijo() {
        return descuentoFijo;
    }

    public void setDescuentoFijo(Double descuentoFijo) {
        this.descuentoFijo = descuentoFijo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public String getDiasSemana() {
        return diasSemana;
    }

    public void setDiasSemana(String diasSemana) {
        this.diasSemana = diasSemana;
    }

    public Cancha getCancha() {
        return cancha;
    }

    public void setCancha(Cancha cancha) {
        this.cancha = cancha;
    }

    public String getTipoCancha() {
        return tipoCancha;
    }

    public void setTipoCancha(String tipoCancha) {
        this.tipoCancha = tipoCancha;
    }

    public Double getMontoMinimo() {
        return montoMinimo;
    }

    public void setMontoMinimo(Double montoMinimo) {
        this.montoMinimo = montoMinimo;
    }

    public Integer getUsosMaximos() {
        return usosMaximos;
    }

    public void setUsosMaximos(Integer usosMaximos) {
        this.usosMaximos = usosMaximos;
    }

    public Integer getUsosPorUsuario() {
        return usosPorUsuario;
    }

    public void setUsosPorUsuario(Integer usosPorUsuario) {
        this.usosPorUsuario = usosPorUsuario;
    }

    public Integer getUsosActuales() {
        return usosActuales;
    }

    public void setUsosActuales(Integer usosActuales) {
        this.usosActuales = usosActuales;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public String getCodigoPromocional() {
        return codigoPromocional;
    }

    public void setCodigoPromocional(String codigoPromocional) {
        this.codigoPromocional = codigoPromocional;
    }

    public Boolean getRequiereCodigo() {
        return requiereCodigo;
    }

    public void setRequiereCodigo(Boolean requiereCodigo) {
        this.requiereCodigo = requiereCodigo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(String creadoPor) {
        this.creadoPor = creadoPor;
    }

    public Integer getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Integer prioridad) {
        this.prioridad = prioridad;
    }
}
