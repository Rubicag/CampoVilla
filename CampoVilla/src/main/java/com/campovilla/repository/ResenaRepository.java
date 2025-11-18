package com.campovilla.repository;

import com.campovilla.model.Resena;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Integer> {
    
    // Buscar por cancha
    Page<Resena> findByCanchaIdAndActivaTrue(Integer idCancha, Pageable pageable);
    
    // Buscar por usuario
    Page<Resena> findByUsuarioIdAndActivaTrue(Integer idUsuario, Pageable pageable);
    
    // Buscar por reserva
    Optional<Resena> findByReservaIdAndActivaTrue(Integer idReserva);
    
    // Buscar reseñas aprobadas
    Page<Resena> findByCanchaIdAndAprobadaTrueAndActivaTrue(Integer idCancha, Pageable pageable);
    
    // Buscar reseñas pendientes de aprobación
    Page<Resena> findByAprobadaFalseAndActivaTrue(Pageable pageable);
    
    // Buscar reseñas reportadas
    Page<Resena> findByReportadaTrueAndActivaTrue(Pageable pageable);
    
    // Verificar si el usuario ya reseñó esta cancha desde una reserva específica
    boolean existsByUsuarioIdAndReservaIdAndActivaTrue(Integer idUsuario, Integer idReserva);
    
    // Calcular calificación promedio por cancha
    @Query("SELECT AVG(r.calificacion) FROM Resena r WHERE r.cancha.id = :idCancha AND r.aprobada = true AND r.activa = true")
    Double calcularPromedioCalificacion(@Param("idCancha") Integer idCancha);
    
    // Contar reseñas por cancha
    @Query("SELECT COUNT(r) FROM Resena r WHERE r.cancha.id = :idCancha AND r.aprobada = true AND r.activa = true")
    Long contarResenasPorCancha(@Param("idCancha") Integer idCancha);
    
    // Estadísticas de calificación por cancha
    @Query("SELECT r.calificacion, COUNT(r) FROM Resena r WHERE r.cancha.id = :idCancha AND r.aprobada = true AND r.activa = true GROUP BY r.calificacion ORDER BY r.calificacion DESC")
    List<Object[]> obtenerDistribucionCalificaciones(@Param("idCancha") Integer idCancha);
    
    // Top canchas mejor calificadas
    @Query("SELECT r.cancha.id, r.cancha.nombre, AVG(r.calificacion) as promedio, COUNT(r) as total " +
           "FROM Resena r WHERE r.aprobada = true AND r.activa = true " +
           "GROUP BY r.cancha.id, r.cancha.nombre " +
           "HAVING COUNT(r) >= :minimoResenas " +
           "ORDER BY promedio DESC")
    List<Object[]> obtenerTopCanchasMejorCalificadas(@Param("minimoResenas") Long minimoResenas, Pageable pageable);
    
    // Buscar reseñas verificadas (de reservas confirmadas)
    Page<Resena> findByCanchaIdAndVerificadaTrueAndAprobadaTrueAndActivaTrue(Integer idCancha, Pageable pageable);
}
