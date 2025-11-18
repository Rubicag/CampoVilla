package com.campovilla.service;

import com.campovilla.exception.BusinessException;
import com.campovilla.exception.ResourceNotFoundException;
import com.campovilla.model.Reserva;
import com.campovilla.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReservaService {
    @Autowired
    private ReservaRepository reservaRepository;

    public List<Reserva> findAll() {
        return reservaRepository.findAll();
    }
    
    /**
     * Obtiene todas las reservas con paginación
     */
    public Page<Reserva> findAllPaginated(Pageable pageable) {
        return reservaRepository.findAll(pageable);
    }

    public Optional<Reserva> findById(Integer id) {
        return reservaRepository.findById(id);
    }
    
    /**
     * Busca una reserva por ID o lanza excepción
     */
    public Reserva findByIdOrThrow(Integer id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
    }

    public Reserva save(Reserva reserva) {
        // Establecer estado por defecto
        if (reserva.getEstado() == null || reserva.getEstado().isEmpty()) {
            reserva.setEstado("Pendiente");
        }
        return reservaRepository.save(reserva);
    }

    public void deleteById(Integer id) {
        if (!reservaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reserva", "id", id);
        }
        reservaRepository.deleteById(id);
    }
    
    public List<Reserva> findByUsuario(Integer idUsuario) {
        return reservaRepository.findByUsuario_Id(idUsuario);
    }
    
    /**
     * Obtiene reservas por usuario con paginación
     */
    public Page<Reserva> findByUsuarioPaginated(Integer idUsuario, Pageable pageable) {
        return reservaRepository.findByUsuario_Id(idUsuario, pageable);
    }
    
    public List<Reserva> findByCancha(Integer idCancha) {
        return reservaRepository.findByCancha_Id(idCancha);
    }
    
    /**
     * Obtiene reservas por cancha con paginación
     */
    public Page<Reserva> findByCanchaPaginated(Integer idCancha, Pageable pageable) {
        return reservaRepository.findByCancha_Id(idCancha, pageable);
    }
    
    public boolean verificarDisponibilidad(Integer idCancha, Date fecha, Time horaInicio, Time horaFin) {
        List<Reserva> conflictos = reservaRepository.findReservasConflictivas(idCancha, fecha, horaInicio, horaFin);
        return conflictos.isEmpty();
    }
    
    public Reserva crearReserva(Reserva reserva) {
        // Validar disponibilidad
        boolean disponible = verificarDisponibilidad(
            reserva.getCancha().getId(),
            reserva.getFechaReserva(),
            reserva.getHoraInicio(),
            reserva.getHoraFin()
        );
        
        if (!disponible) {
            throw new BusinessException("La cancha no está disponible en ese horario");
        }
        
        return save(reserva);
    }
    
    /**
     * Cancela una reserva existente
     */
    public Reserva cancelarReserva(Integer idReserva, String motivo) {
        Reserva reserva = findByIdOrThrow(idReserva);
        
        if ("Cancelada".equals(reserva.getEstado())) {
            throw new BusinessException("La reserva ya está cancelada");
        }
        
        if ("Completada".equals(reserva.getEstado())) {
            throw new BusinessException("No se puede cancelar una reserva completada");
        }
        
        reserva.setEstado("Cancelada");
        return reservaRepository.save(reserva);
    }
}
