package com.campovilla.service;

import com.campovilla.dto.ResenaDTO;
import com.campovilla.exception.BusinessException;
import com.campovilla.exception.ResourceNotFoundException;
import com.campovilla.model.*;
import com.campovilla.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ResenaService {

    @Autowired
    private ResenaRepository resenaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CanchaRepository canchaRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    // Crear una nueva reseña
    public ResenaDTO crearResena(ResenaDTO dto) {
        // Validar que el usuario existe
        Usuario usuario = usuarioRepository.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        // Validar que la cancha existe
        Cancha cancha = canchaRepository.findById(dto.getIdCancha())
                .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada"));

        // Si tiene reserva asociada, validar
        Reserva reserva = null;
        if (dto.getIdReserva() != null) {
            reserva = reservaRepository.findById(dto.getIdReserva())
                    .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada"));

            // Verificar que la reserva pertenece al usuario
            if (!reserva.getUsuario().getId().equals(usuario.getId())) {
                throw new BusinessException("La reserva no pertenece al usuario");
            }

            // Verificar que no haya reseñado ya esta reserva
            if (resenaRepository.existsByUsuarioIdAndReservaIdAndActivaTrue(usuario.getId(), reserva.getId())) {
                throw new BusinessException("Ya has reseñado esta reserva");
            }

            // Verificar que la reserva esté completada
            if (!reserva.getEstado().equals("COMPLETADA")) {
                throw new BusinessException("Solo puedes reseñar reservas completadas");
            }
        }

        // Crear la reseña
        Resena resena = new Resena();
        resena.setUsuario(usuario);
        resena.setCancha(cancha);
        resena.setReserva(reserva);
        resena.setCalificacion(dto.getCalificacion());
        resena.setComentario(dto.getComentario());
        resena.setActiva(true);
        resena.setAprobada(false); // Requiere moderación
        resena.setReportada(false);
        resena.setVerificada(reserva != null); // Verificada si viene de una reserva

        resena = resenaRepository.save(resena);
        return convertirADTO(resena);
    }

    // Obtener reseñas de una cancha (aprobadas y activas)
    public Page<ResenaDTO> obtenerResenasPorCancha(Integer idCancha, Pageable pageable) {
        if (!canchaRepository.existsById(idCancha)) {
            throw new ResourceNotFoundException("Cancha no encontrada");
        }
        return resenaRepository.findByCanchaIdAndAprobadaTrueAndActivaTrue(idCancha, pageable)
                .map(this::convertirADTO);
    }

    // Obtener reseñas de un usuario
    public Page<ResenaDTO> obtenerResenasPorUsuario(Integer idUsuario, Pageable pageable) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new ResourceNotFoundException("Usuario no encontrado");
        }
        return resenaRepository.findByUsuarioIdAndActivaTrue(idUsuario, pageable)
                .map(this::convertirADTO);
    }

    // Obtener reseñas pendientes de aprobación (ADMIN)
    public Page<ResenaDTO> obtenerResenasPendientes(Pageable pageable) {
        return resenaRepository.findByAprobadaFalseAndActivaTrue(pageable)
                .map(this::convertirADTO);
    }

    // Aprobar una reseña (ADMIN)
    public ResenaDTO aprobarResena(Integer id) {
        Resena resena = resenaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña no encontrada"));

        if (resena.getAprobada()) {
            throw new BusinessException("La reseña ya está aprobada");
        }

        resena.setAprobada(true);
        resena = resenaRepository.save(resena);
        return convertirADTO(resena);
    }

    // Reportar una reseña
    public ResenaDTO reportarResena(Integer id, String motivo) {
        Resena resena = resenaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña no encontrada"));

        if (resena.getReportada()) {
            throw new BusinessException("La reseña ya ha sido reportada");
        }

        resena.setReportada(true);
        resena.setMotivoReporte(motivo);
        resena = resenaRepository.save(resena);
        return convertirADTO(resena);
    }

    // Responder a una reseña (PROPIETARIO/ADMIN)
    public ResenaDTO responderResena(Integer id, String respuesta) {
        Resena resena = resenaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña no encontrada"));

        resena.setRespuestaPropietario(respuesta);
        resena.setFechaRespuesta(LocalDateTime.now());
        resena = resenaRepository.save(resena);
        return convertirADTO(resena);
    }

    // Desactivar una reseña (soft delete)
    public void desactivarResena(Integer id) {
        Resena resena = resenaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña no encontrada"));
        resena.setActiva(false);
        resenaRepository.save(resena);
    }

    // Obtener estadísticas de calificación de una cancha
    public Map<String, Object> obtenerEstadisticasCancha(Integer idCancha) {
        if (!canchaRepository.existsById(idCancha)) {
            throw new ResourceNotFoundException("Cancha no encontrada");
        }

        Map<String, Object> estadisticas = new HashMap<>();
        
        // Promedio
        Double promedio = resenaRepository.calcularPromedioCalificacion(idCancha);
        estadisticas.put("promedioCalificacion", promedio != null ? Math.round(promedio * 10.0) / 10.0 : 0.0);
        
        // Total de reseñas
        Long total = resenaRepository.contarResenasPorCancha(idCancha);
        estadisticas.put("totalResenas", total);
        
        // Distribución de calificaciones
        List<Object[]> distribucion = resenaRepository.obtenerDistribucionCalificaciones(idCancha);
        Map<Integer, Long> distribucionMap = new HashMap<>();
        for (int i = 5; i >= 1; i--) {
            distribucionMap.put(i, 0L);
        }
        for (Object[] row : distribucion) {
            distribucionMap.put((Integer) row[0], (Long) row[1]);
        }
        estadisticas.put("distribucionCalificaciones", distribucionMap);
        
        return estadisticas;
    }

    // Obtener top canchas mejor calificadas
    public List<Map<String, Object>> obtenerTopCanchas(int limite) {
        Pageable pageable = Pageable.ofSize(limite);
        List<Object[]> resultados = resenaRepository.obtenerTopCanchasMejorCalificadas(3L, pageable);
        
        return resultados.stream().map(row -> {
            Map<String, Object> cancha = new HashMap<>();
            cancha.put("idCancha", row[0]);
            cancha.put("nombreCancha", row[1]);
            cancha.put("promedio", Math.round((Double) row[2] * 10.0) / 10.0);
            cancha.put("totalResenas", row[3]);
            return cancha;
        }).toList();
    }

    // Convertir entidad a DTO
    private ResenaDTO convertirADTO(Resena resena) {
        ResenaDTO dto = new ResenaDTO();
        dto.setId(resena.getId());
        dto.setIdUsuario(resena.getUsuario().getId());
        dto.setNombreUsuario(resena.getUsuario().getNombre());
        dto.setIdCancha(resena.getCancha().getId());
        dto.setNombreCancha(resena.getCancha().getNombre());
        dto.setIdReserva(resena.getReserva() != null ? resena.getReserva().getId() : null);
        dto.setCalificacion(resena.getCalificacion());
        dto.setComentario(resena.getComentario());
        dto.setFechaCreacion(resena.getFechaCreacion());
        dto.setFechaModificacion(resena.getFechaModificacion());
        dto.setAprobada(resena.getAprobada());
        dto.setActiva(resena.getActiva());
        dto.setReportada(resena.getReportada());
        dto.setMotivoReporte(resena.getMotivoReporte());
        dto.setRespuestaPropietario(resena.getRespuestaPropietario());
        dto.setFechaRespuesta(resena.getFechaRespuesta());
        dto.setVerificada(resena.getVerificada());
        return dto;
    }
}
