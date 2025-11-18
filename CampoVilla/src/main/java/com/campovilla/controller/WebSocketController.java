package com.campovilla.controller;

import com.campovilla.dto.NotificacionWebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;

@Controller
@RequestMapping("/websocket")
public class WebSocketController {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketController.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Recibe mensajes del cliente y los reenvía a todos los suscriptores
     */
    @MessageMapping("/notificacion")
    @SendTo("/topic/notificaciones")
    public NotificacionWebSocket enviarNotificacionGlobal(@Payload NotificacionWebSocket notificacion) {
        logger.info("Enviando notificación global: {}", notificacion.getTitulo());
        return notificacion;
    }

    /**
     * Envía notificación a un usuario específico
     */
    @MessageMapping("/notificacion-privada")
    @SendToUser("/queue/notificaciones")
    public NotificacionWebSocket enviarNotificacionPrivada(
            @Payload NotificacionWebSocket notificacion,
            Principal principal) {
        
        logger.info("Enviando notificación privada a: {}", principal.getName());
        return notificacion;
    }

    /**
     * Endpoint REST para enviar notificaciones programáticas
     */
    @PostMapping("/api/enviar-notificacion")
    @ResponseBody
    public void enviarNotificacion(@RequestBody NotificacionWebSocket notificacion) {
        if (notificacion.getIdUsuario() != null) {
            // Enviar a usuario específico
            messagingTemplate.convertAndSendToUser(
                    notificacion.getIdUsuario().toString(),
                    "/queue/notificaciones",
                    notificacion
            );
            logger.info("Notificación enviada al usuario: {}", notificacion.getIdUsuario());
        } else {
            // Enviar a todos
            messagingTemplate.convertAndSend("/topic/notificaciones", notificacion);
            logger.info("Notificación global enviada: {}", notificacion.getTitulo());
        }
    }

    /**
     * Envía notificación de nueva reserva
     */
    public void notificarNuevaReserva(Integer idReserva, Integer idUsuario, String mensaje) {
        NotificacionWebSocket notificacion = NotificacionWebSocket.builder()
                .tipo("NUEVA_RESERVA")
                .titulo("Nueva Reserva Creada")
                .mensaje(mensaje)
                .idReserva(idReserva)
                .idUsuario(idUsuario)
                .prioridad("ALTA")
                .build();

        enviarNotificacion(notificacion);
    }

    /**
     * Envía notificación de cancelación
     */
    public void notificarCancelacion(Integer idReserva, Integer idUsuario, String mensaje) {
        NotificacionWebSocket notificacion = NotificacionWebSocket.builder()
                .tipo("CANCELACION")
                .titulo("Reserva Cancelada")
                .mensaje(mensaje)
                .idReserva(idReserva)
                .idUsuario(idUsuario)
                .prioridad("ALTA")
                .build();

        enviarNotificacion(notificacion);
    }

    /**
     * Envía notificación de pago confirmado
     */
    public void notificarPagoConfirmado(Integer idReserva, Integer idUsuario, String mensaje) {
        NotificacionWebSocket notificacion = NotificacionWebSocket.builder()
                .tipo("PAGO_CONFIRMADO")
                .titulo("Pago Confirmado")
                .mensaje(mensaje)
                .idReserva(idReserva)
                .idUsuario(idUsuario)
                .prioridad("MEDIA")
                .build();

        enviarNotificacion(notificacion);
    }

    /**
     * Envía recordatorio de reserva próxima
     */
    public void notificarRecordatorio(Integer idReserva, Integer idUsuario, String mensaje) {
        NotificacionWebSocket notificacion = NotificacionWebSocket.builder()
                .tipo("RECORDATORIO")
                .titulo("Recordatorio de Reserva")
                .mensaje(mensaje)
                .idReserva(idReserva)
                .idUsuario(idUsuario)
                .prioridad("MEDIA")
                .build();

        enviarNotificacion(notificacion);
    }
}
