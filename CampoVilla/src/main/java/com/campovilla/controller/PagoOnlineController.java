package com.campovilla.controller;

import com.campovilla.dto.PagoRequestDTO;
import com.campovilla.dto.PagoResponseDTO;
import com.campovilla.service.PagoOnlineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pagos-online")
@Tag(name = "Pagos Online", description = "API para procesar pagos online con MercadoPago y otros métodos")
public class PagoOnlineController {

    private static final Logger logger = LoggerFactory.getLogger(PagoOnlineController.class);

    @Autowired
    private PagoOnlineService pagoOnlineService;

    /**
     * Procesa un pago con MercadoPago
     */
    @PostMapping("/mercadopago")
    @Operation(summary = "Procesar pago con MercadoPago", 
               description = "Procesa un pago utilizando la pasarela de MercadoPago")
    public ResponseEntity<PagoResponseDTO> procesarPagoMercadoPago(
            @Valid @RequestBody PagoRequestDTO request) {
        
        logger.info("Solicitud de pago MercadoPago para reserva: {}", request.getIdReserva());
        PagoResponseDTO response = pagoOnlineService.procesarPagoMercadoPago(request);
        
        return response.getSuccess() 
                ? ResponseEntity.ok(response) 
                : ResponseEntity.badRequest().body(response);
    }

    /**
     * Registra un pago en efectivo
     */
    @PostMapping("/efectivo")
    @Operation(summary = "Registrar pago en efectivo", 
               description = "Registra un pago en efectivo pendiente de confirmación")
    public ResponseEntity<PagoResponseDTO> procesarPagoEfectivo(
            @Valid @RequestBody PagoRequestDTO request) {
        
        logger.info("Registro de pago en efectivo para reserva: {}", request.getIdReserva());
        PagoResponseDTO response = pagoOnlineService.procesarPagoEfectivo(request);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Confirma un pago en efectivo (uso interno/admin)
     */
    @PostMapping("/efectivo/{idPago}/confirmar")
    @Operation(summary = "Confirmar pago en efectivo", 
               description = "Confirma un pago en efectivo previamente registrado")
    public ResponseEntity<String> confirmarPagoEfectivo(@PathVariable Integer idPago) {
        logger.info("Confirmando pago en efectivo: {}", idPago);
        pagoOnlineService.confirmarPagoEfectivo(idPago);
        return ResponseEntity.ok("Pago confirmado exitosamente");
    }

    /**
     * Webhook para notificaciones de MercadoPago
     */
    @PostMapping("/webhook/mercadopago")
    @Operation(summary = "Webhook de MercadoPago", 
               description = "Endpoint para recibir notificaciones de MercadoPago")
    public ResponseEntity<Void> webhookMercadoPago(
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Long id) {
        
        logger.info("Webhook MercadoPago recibido - Topic: {}, ID: {}", topic, id);
        
        if (topic != null && id != null) {
            pagoOnlineService.procesarWebhookMercadoPago(topic, id);
        }
        
        return ResponseEntity.ok().build();
    }

    /**
     * Obtiene la clave pública de MercadoPago para el frontend
     */
    @GetMapping("/mercadopago/public-key")
    @Operation(summary = "Obtener clave pública de MercadoPago")
    public ResponseEntity<String> getPublicKey() {
        return ResponseEntity.ok(pagoOnlineService.getPublicKey());
    }
}
