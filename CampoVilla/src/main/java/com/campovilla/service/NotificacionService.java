package com.campovilla.service;

import com.campovilla.model.Notificacion;
import com.campovilla.model.Reserva;
import com.campovilla.model.Usuario;
import com.campovilla.repository.NotificacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificacionService {
    
    @Autowired
    private NotificacionRepository notificacionRepository;
    
    @Autowired
    private ReservaService reservaService;
    
    /**
     * Crear una notificación
     */
    public Notificacion crearNotificacion(Usuario usuario, String tipo, String titulo, String mensaje, Reserva reserva) {
        Notificacion notificacion = new Notificacion(usuario, tipo, titulo, mensaje);
        notificacion.setReserva(reserva);
        return notificacionRepository.save(notificacion);
    }
    
    /**
     * Obtener notificaciones de un usuario
     */
    public List<Notificacion> obtenerNotificacionesUsuario(Usuario usuario) {
        return notificacionRepository.findByUsuarioOrderByFechaEnvioDesc(usuario);
    }
    
    /**
     * Obtener notificaciones no leídas de un usuario
     */
    public List<Notificacion> obtenerNotificacionesNoLeidas(Usuario usuario) {
        return notificacionRepository.findByUsuarioAndLeidaOrderByFechaEnvioDesc(usuario, false);
    }
    
    /**
     * Contar notificaciones no leídas
     */
    public Long contarNotificacionesNoLeidas(Usuario usuario) {
        return notificacionRepository.countByUsuarioAndLeida(usuario, false);
    }
    
    /**
     * Marcar notificación como leída
     */
    public void marcarComoLeida(Integer idNotificacion) {
        notificacionRepository.findById(idNotificacion).ifPresent(notif -> {
            notif.setLeida(true);
            notificacionRepository.save(notif);
        });
    }
    
    /**
     * Marcar todas las notificaciones como leídas
     */
    public void marcarTodasComoLeidas(Usuario usuario) {
        List<Notificacion> noLeidas = obtenerNotificacionesNoLeidas(usuario);
        noLeidas.forEach(notif -> {
            notif.setLeida(true);
            notificacionRepository.save(notif);
        });
    }
    
    /**
     * Enviar notificación de confirmación de reserva
     */
    public void enviarNotificacionConfirmacionReserva(Reserva reserva) {
        if (reserva.getUsuario() != null) {
            String titulo = "Reserva Confirmada";
            String mensaje = String.format(
                "Tu reserva para %s el %s a las %s ha sido confirmada. ¡Te esperamos!",
                reserva.getCancha() != null ? reserva.getCancha().getNombre() : "la cancha",
                reserva.getFechaReserva(),
                reserva.getHoraInicio()
            );
            crearNotificacion(reserva.getUsuario(), "CONFIRMACION", titulo, mensaje, reserva);
        }
    }
    
    /**
     * Enviar notificación de recordatorio (24 horas antes)
     */
    public void enviarNotificacionRecordatorio(Reserva reserva) {
        if (reserva.getUsuario() != null) {
            String titulo = "Recordatorio de Reserva";
            String mensaje = String.format(
                "Recordatorio: Tienes una reserva mañana en %s a las %s. ¡No olvides asistir!",
                reserva.getCancha() != null ? reserva.getCancha().getNombre() : "la cancha",
                reserva.getHoraInicio()
            );
            crearNotificacion(reserva.getUsuario(), "RECORDATORIO", titulo, mensaje, reserva);
        }
    }
    
    /**
     * Enviar notificación de cancelación
     */
    public void enviarNotificacionCancelacion(Reserva reserva) {
        if (reserva.getUsuario() != null) {
            String titulo = "Reserva Cancelada";
            String mensaje = String.format(
                "Tu reserva para %s el %s a las %s ha sido cancelada.",
                reserva.getCancha() != null ? reserva.getCancha().getNombre() : "la cancha",
                reserva.getFechaReserva(),
                reserva.getHoraInicio()
            );
            crearNotificacion(reserva.getUsuario(), "CANCELACION", titulo, mensaje, reserva);
        }
    }
    
    /**
     * Enviar notificación de pago pendiente
     */
    public void enviarNotificacionPagoPendiente(Reserva reserva) {
        if (reserva.getUsuario() != null) {
            String titulo = "Pago Pendiente";
            String mensaje = String.format(
                "Recordatorio: Tienes un pago pendiente para tu reserva del %s a las %s. Por favor, completa el pago para confirmar tu reserva.",
                reserva.getFechaReserva(),
                reserva.getHoraInicio()
            );
            crearNotificacion(reserva.getUsuario(), "PAGO", titulo, mensaje, reserva);
        }
    }
    
    /**
     * Tarea programada: Enviar recordatorios automáticos (se ejecuta cada hora)
     */
    @Scheduled(cron = "0 0 * * * *") // Cada hora en punto
    public void enviarRecordatoriosAutomaticos() {
        try {
            LocalDate mañana = LocalDate.now().plusDays(1);
            List<Reserva> reservas = reservaService.findAll();
            
            for (Reserva reserva : reservas) {
                // Verificar si la reserva es para mañana
                if (reserva.getFechaReserva() != null) {
                    LocalDate fechaReserva = reserva.getFechaReserva().toLocalDate();
                    
                    if (fechaReserva.equals(mañana) && 
                        (reserva.getEstado().contains("Confirmad") || reserva.getEstado().contains("Pendiente"))) {
                        // Verificar si ya se envió el recordatorio
                        List<Notificacion> notificaciones = notificacionRepository.findByUsuarioOrderByFechaEnvioDesc(reserva.getUsuario());
                        boolean yaEnviado = notificaciones.stream()
                            .anyMatch(n -> n.getReserva() != null && 
                                          n.getReserva().getId().equals(reserva.getId()) &&
                                          n.getTipo().equals("RECORDATORIO"));
                        
                        if (!yaEnviado) {
                            enviarNotificacionRecordatorio(reserva);
                            System.out.println("Recordatorio enviado para reserva ID: " + reserva.getId());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al enviar recordatorios automáticos: " + e.getMessage());
        }
    }
    
    /**
     * Tarea programada: Enviar recordatorios de pago (se ejecuta diariamente a las 10:00 AM)
     */
    @Scheduled(cron = "0 0 10 * * *") // Todos los días a las 10:00 AM
    public void enviarRecordatoriosPagoPendiente() {
        try {
            List<Reserva> reservas = reservaService.findAll();
            
            for (Reserva reserva : reservas) {
                if (reserva.getEstado() != null && 
                    (reserva.getEstado().contains("Pendiente") || reserva.getEstado().contains("Pago"))) {
                    
                    // Verificar si no se ha enviado recordatorio en las últimas 24 horas
                    List<Notificacion> notificaciones = notificacionRepository.findByUsuarioOrderByFechaEnvioDesc(reserva.getUsuario());
                    boolean recienteEnviado = notificaciones.stream()
                        .anyMatch(n -> n.getReserva() != null && 
                                      n.getReserva().getId().equals(reserva.getId()) &&
                                      n.getTipo().equals("PAGO") &&
                                      n.getFechaEnvio().isAfter(LocalDateTime.now().minusHours(24)));
                    
                    if (!recienteEnviado) {
                        enviarNotificacionPagoPendiente(reserva);
                        System.out.println("Recordatorio de pago enviado para reserva ID: " + reserva.getId());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al enviar recordatorios de pago: " + e.getMessage());
        }
    }
}
