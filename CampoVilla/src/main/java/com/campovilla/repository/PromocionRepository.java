package com.campovilla.repository;

import com.campovilla.model.Promocion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromocionRepository extends JpaRepository<Promocion, Integer> {
    
    // Buscar por código promocional
    Optional<Promocion> findByCodigoPromocionalAndActivaTrue(String codigo);
    
    // Buscar promociones activas y vigentes
    @Query("SELECT p FROM Promocion p WHERE p.activa = true " +
           "AND p.fechaInicio <= :fecha " +
           "AND p.fechaFin >= :fecha " +
           "AND (p.usosMaximos IS NULL OR p.usosActuales < p.usosMaximos)")
    List<Promocion> findPromocionesVigentes(@Param("fecha") LocalDate fecha);
    
    // Buscar promociones por cancha
    @Query("SELECT p FROM Promocion p WHERE p.activa = true " +
           "AND (p.cancha.id = :idCancha OR p.cancha IS NULL) " +
           "AND p.fechaInicio <= :fecha " +
           "AND p.fechaFin >= :fecha")
    List<Promocion> findPromocionesParaCancha(@Param("idCancha") Integer idCancha, @Param("fecha") LocalDate fecha);
    
    // Buscar promociones por tipo de cancha
    @Query("SELECT p FROM Promocion p WHERE p.activa = true " +
           "AND (p.tipoCancha = :tipoCancha OR p.tipoCancha IS NULL) " +
           "AND p.fechaInicio <= :fecha " +
           "AND p.fechaFin >= :fecha")
    List<Promocion> findPromocionesParaTipoCancha(@Param("tipoCancha") String tipoCancha, @Param("fecha") LocalDate fecha);
    
    // Buscar promociones que requieren código
    Page<Promocion> findByRequiereCodigoTrueAndActivaTrue(Pageable pageable);
    
    // Buscar promociones automáticas (sin código)
    @Query("SELECT p FROM Promocion p WHERE p.activa = true " +
           "AND p.requiereCodigo = false " +
           "AND p.fechaInicio <= :fecha " +
           "AND p.fechaFin >= :fecha " +
           "ORDER BY p.prioridad DESC")
    List<Promocion> findPromocionesAutomaticas(@Param("fecha") LocalDate fecha);
    
    // Buscar todas las promociones paginadas
    Page<Promocion> findByActivaTrue(Pageable pageable);
    
    // Buscar promociones por rango de fechas
    @Query("SELECT p FROM Promocion p WHERE p.activa = true " +
           "AND p.fechaInicio <= :fechaFin " +
           "AND p.fechaFin >= :fechaInicio")
    List<Promocion> findPromocionesPorRango(@Param("fechaInicio") LocalDate fechaInicio, 
                                            @Param("fechaFin") LocalDate fechaFin);
    
    // Buscar promociones próximas a vencer (últimos 7 días)
    @Query("SELECT p FROM Promocion p WHERE p.activa = true " +
           "AND p.fechaFin BETWEEN :hoy AND :dentro7Dias")
    List<Promocion> findPromocionesProximasVencer(@Param("hoy") LocalDate hoy, 
                                                   @Param("dentro7Dias") LocalDate dentro7Dias);
    
    // Estadísticas: Total usos de promociones
    @Query("SELECT SUM(p.usosActuales) FROM Promocion p WHERE p.activa = true")
    Long contarTotalUsos();
    
    // Promociones más utilizadas
    @Query("SELECT p FROM Promocion p WHERE p.activa = true ORDER BY p.usosActuales DESC")
    List<Promocion> findPromocionesMasUtilizadas(Pageable pageable);
}
