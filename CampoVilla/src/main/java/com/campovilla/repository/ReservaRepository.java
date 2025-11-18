package com.campovilla.repository;

import com.campovilla.model.Reserva;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Time;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Integer> {
    List<Reserva> findByUsuario_Id(Integer idUsuario);
    Page<Reserva> findByUsuario_Id(Integer idUsuario, Pageable pageable);
    
    List<Reserva> findByCancha_Id(Integer idCancha);
    Page<Reserva> findByCancha_Id(Integer idCancha, Pageable pageable);
    
    List<Reserva> findByEstado(String estado);
    Page<Reserva> findByEstado(String estado, Pageable pageable);
    
    // Queries para métricas del dashboard
    Long countByEstado(String estado);
    Long countByFechaReservaAfter(Date fecha);
    Long countByFechaReservaBetween(Date inicio, Date fin);
    Long countByFechaReserva(Date fecha);
    
    @Query("SELECT r FROM Reserva r WHERE r.cancha.id = :idCancha AND r.fechaReserva = :fecha " +
           "AND ((r.horaInicio <= :horaInicio AND r.horaFin > :horaInicio) " +
           "OR (r.horaInicio < :horaFin AND r.horaFin >= :horaFin) " +
           "OR (r.horaInicio >= :horaInicio AND r.horaFin <= :horaFin))")
    List<Reserva> findReservasConflictivas(Integer idCancha, Date fecha, Time horaInicio, Time horaFin);
}
