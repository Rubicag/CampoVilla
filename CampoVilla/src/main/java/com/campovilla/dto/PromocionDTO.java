package com.campovilla.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PromocionDTO {
    
    private Integer id;

    @NotBlank(message = "El nombre de la promoción es obligatorio")
    @Size(max = 200, message = "El nombre no puede superar los 200 caracteres")
    private String nombre;

    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres")
    private String descripcion;

    @NotBlank(message = "El tipo de promoción es obligatorio")
    @Pattern(regexp = "DESCUENTO_PORCENTAJE|DESCUENTO_FIJO|2X1|HORAS_GRATIS", 
             message = "Tipo inválido: debe ser DESCUENTO_PORCENTAJE, DESCUENTO_FIJO, 2X1 o HORAS_GRATIS")
    private String tipo;

    @DecimalMin(value = "0.0", message = "El descuento no puede ser negativo")
    @DecimalMax(value = "100.0", message = "El descuento no puede superar el 100%")
    private Double descuentoPorcentaje;

    @DecimalMin(value = "0.0", message = "El descuento no puede ser negativo")
    private Double descuentoFijo;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDate fechaFin;

    private String horaInicio;
    private String horaFin;
    private String diasSemana;
    private Integer idCancha;
    private String nombreCancha;
    private String tipoCancha;

    @DecimalMin(value = "0.0", message = "El monto mínimo no puede ser negativo")
    private Double montoMinimo;

    @Min(value = 1, message = "Los usos máximos deben ser al menos 1")
    private Integer usosMaximos;

    @Min(value = 1, message = "Los usos por usuario deben ser al menos 1")
    private Integer usosPorUsuario;

    private Integer usosActuales;
    private Boolean activa;

    @Size(max = 50, message = "El código promocional no puede superar los 50 caracteres")
    private String codigoPromocional;

    private Boolean requiereCodigo;
    private LocalDateTime fechaCreacion;
    private String creadoPor;

    @Min(value = 1, message = "La prioridad debe ser al menos 1")
    @Max(value = 10, message = "La prioridad no puede superar 10")
    private Integer prioridad;

    // Campos calculados
    private Boolean vigente;
    private Integer usosRestantes;

    // Constructores
    public PromocionDTO() {
    }

    public PromocionDTO(String nombre, String tipo, LocalDate fechaInicio, LocalDate fechaFin) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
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

    public Integer getIdCancha() {
        return idCancha;
    }

    public void setIdCancha(Integer idCancha) {
        this.idCancha = idCancha;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public void setNombreCancha(String nombreCancha) {
        this.nombreCancha = nombreCancha;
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

    public Boolean getVigente() {
        return vigente;
    }

    public void setVigente(Boolean vigente) {
        this.vigente = vigente;
    }

    public Integer getUsosRestantes() {
        return usosRestantes;
    }

    public void setUsosRestantes(Integer usosRestantes) {
        this.usosRestantes = usosRestantes;
    }
}
