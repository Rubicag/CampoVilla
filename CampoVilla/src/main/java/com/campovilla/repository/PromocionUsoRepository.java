package com.campovilla.repository;

import com.campovilla.model.PromocionUso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PromocionUsoRepository extends JpaRepository<PromocionUso, Integer> {
    
    // Contar usos por usuario y promoción
    long countByPromocionIdAndUsuarioId(Integer idPromocion, Integer idUsuario);
    
    // Verificar si el usuario ya usó la promoción
    boolean existsByPromocionIdAndUsuarioId(Integer idPromocion, Integer idUsuario);
    
    // Obtener historial de usos por usuario
    List<PromocionUso> findByUsuarioIdOrderByFechaUsoDesc(Integer idUsuario);
    
    // Obtener usos por promoción
    List<PromocionUso> findByPromocionIdOrderByFechaUsoDesc(Integer idPromocion);
    
    // Estadísticas: Total ahorrado por usuario
    @Query("SELECT SUM(pu.montoDescuento) FROM PromocionUso pu WHERE pu.usuario.id = :idUsuario")
    Double calcularTotalAhorradoPorUsuario(@Param("idUsuario") Integer idUsuario);
    
    // Estadísticas: Total descuentos otorgados en un periodo
    @Query("SELECT SUM(pu.montoDescuento) FROM PromocionUso pu WHERE pu.fechaUso BETWEEN :fechaInicio AND :fechaFin")
    Double calcularTotalDescuentosEnPeriodo(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                            @Param("fechaFin") LocalDateTime fechaFin);
}
