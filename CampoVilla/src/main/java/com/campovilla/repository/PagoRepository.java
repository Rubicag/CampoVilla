package com.campovilla.repository;

import com.campovilla.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {
    List<Pago> findByReserva_Id(Integer idReserva);
    List<Pago> findByEstado(String estado);
    List<Pago> findByMetodoPago(String metodoPago);
    
    // Queries para métricas del dashboard
    @Query("SELECT SUM(p.monto) FROM Pago p WHERE p.estado = :estado")
    Optional<Double> sumMontoByEstado(String estado);
    
    @Query("SELECT SUM(p.monto) FROM Pago p WHERE p.estado = :estado AND p.fechaPago >= :fechaInicio")
    Optional<Double> sumMontoByEstadoAndFechaPagoAfter(String estado, LocalDateTime fechaInicio);
    
    @Query("SELECT SUM(p.monto) FROM Pago p WHERE p.estado = :estado AND p.fechaPago BETWEEN :inicio AND :fin")
    Optional<Double> sumMontoByEstadoAndFechaPagoBetween(String estado, LocalDateTime inicio, LocalDateTime fin);
}
