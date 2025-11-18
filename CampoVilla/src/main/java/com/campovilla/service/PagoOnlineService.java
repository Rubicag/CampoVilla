package com.campovilla.service;

import com.campovilla.dto.PagoRequestDTO;
import com.campovilla.dto.PagoResponseDTO;
import com.campovilla.exception.BusinessException;
import com.campovilla.model.Pago;
import com.campovilla.model.Reserva;
import com.campovilla.repository.PagoRepository;
import com.campovilla.repository.ReservaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio para integración con MercadoPago y otros métodos de pago
 * 
 * NOTA: Esta es una implementación base. Para producción se requiere:
 * 1. Agregar dependencia del SDK de MercadoPago en pom.xml
 * 2. Configurar credenciales en .env
 * 3. Implementar webhooks para notificaciones de pago
 * 4. Manejar diferentes estados de pago
 * 5. Implementar reintentos y manejo de errores robusto
 */
@Service
@Transactional
public class PagoOnlineService {

    private static final Logger logger = LoggerFactory.getLogger(PagoOnlineService.class);

    @Value("${mercadopago.access-token:}")
    private String mercadopagoAccessToken;

    @Value("${mercadopago.public-key:}")
    private String mercadopagoPublicKey;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    /**
     * Procesa un pago utilizando MercadoPago
     * 
     * IMPLEMENTACIÓN SIMPLIFICADA - En producción usar el SDK oficial
     */
    public PagoResponseDTO procesarPagoMercadoPago(PagoRequestDTO request) {
        try {
            logger.info("Procesando pago para reserva: {}", request.getIdReserva());

            // Validar configuración
            if (mercadopagoAccessToken == null || mercadopagoAccessToken.isEmpty()) {
                throw new BusinessException("MercadoPago no está configurado. Configure MERCADOPAGO_ACCESS_TOKEN");
            }

            // Buscar reserva
            Reserva reserva = reservaRepository.findById(request.getIdReserva())
                    .orElseThrow(() -> new BusinessException("Reserva no encontrada"));

            // Validar que no tenga pago completado
            boolean tienePagoCompletado = pagoRepository.findByReserva_Id(request.getIdReserva())
                    .stream()
                    .anyMatch(p -> "Completado".equals(p.getEstado()));

            if (tienePagoCompletado) {
                throw new BusinessException("La reserva ya tiene un pago completado");
            }

            /*
             * AQUÍ IRÍA LA INTEGRACIÓN REAL CON MERCADOPAGO:
             * 
             * MercadoPagoConfig.setAccessToken(mercadopagoAccessToken);
             * 
             * Payment payment = new Payment();
             * payment.setTransactionAmount(new BigDecimal(request.getMonto()));
             * payment.setToken(request.getToken());
             * payment.setDescription(request.getDescripcion());
             * payment.setInstallments(request.getInstallments());
             * payment.setPaymentMethodId(request.getPaymentMethodId());
             * 
             * Payer payer = new Payer();
             * payer.setEmail(request.getEmail());
             * payment.setPayer(payer);
             * 
             * payment = payment.save();
             */

            // SIMULACIÓN DE PAGO EXITOSO (Para desarrollo)
            String transactionId = "MP-" + System.currentTimeMillis();
            
            // Registrar pago en la base de datos
            Pago pago = new Pago();
            pago.setReserva(reserva);
            pago.setMonto(java.math.BigDecimal.valueOf(request.getMonto()));
            pago.setMetodoPago("MercadoPago");
            pago.setFechaPago(new java.sql.Timestamp(System.currentTimeMillis()));
            pago.setEstado("Completado");
            pago.setTransaccionId(transactionId);
            pago.setComprobante("ticket-" + transactionId + ".pdf");

            pagoRepository.save(pago);

            // Actualizar estado de la reserva
            reserva.setEstado("Confirmada");
            reservaRepository.save(reserva);

            logger.info("Pago procesado exitosamente. Transaction ID: {}", transactionId);

            // Crear respuesta exitosa
            PagoResponseDTO response = PagoResponseDTO.success(
                    "Pago procesado exitosamente",
                    transactionId
            );
            response.setAmount(request.getMonto());
            response.setPaymentMethod("MercadoPago");
            response.setPaymentId(Long.parseLong(transactionId.substring(3)));

            return response;

        } catch (BusinessException e) {
            logger.error("Error de negocio al procesar pago: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error al procesar pago con MercadoPago", e);
            return PagoResponseDTO.error("Error al procesar el pago: " + e.getMessage());
        }
    }

    /**
     * Procesa un pago en efectivo
     */
    public PagoResponseDTO procesarPagoEfectivo(PagoRequestDTO request) {
        try {
            Reserva reserva = reservaRepository.findById(request.getIdReserva())
                    .orElseThrow(() -> new BusinessException("Reserva no encontrada"));

            Pago pago = new Pago();
            pago.setReserva(reserva);
            pago.setMonto(java.math.BigDecimal.valueOf(request.getMonto()));
            pago.setMetodoPago("Efectivo");
            pago.setFechaPago(new java.sql.Timestamp(System.currentTimeMillis()));
            pago.setEstado("Pendiente"); // Se confirma cuando se recibe el pago
            pago.setTransaccionId("EFE-" + System.currentTimeMillis());

            pagoRepository.save(pago);

            return PagoResponseDTO.success(
                    "Pago registrado. Pendiente de confirmación en recepción",
                    pago.getTransaccionId()
            );

        } catch (Exception e) {
            logger.error("Error al registrar pago en efectivo", e);
            return PagoResponseDTO.error("Error al registrar el pago: " + e.getMessage());
        }
    }

    /**
     * Confirma un pago en efectivo (para uso interno)
     */
    @Transactional
    public void confirmarPagoEfectivo(Integer idPago) {
        Pago pago = pagoRepository.findById(idPago)
                .orElseThrow(() -> new BusinessException("Pago no encontrado"));

        if (!"Efectivo".equals(pago.getMetodoPago())) {
            throw new BusinessException("Solo se pueden confirmar pagos en efectivo");
        }

        pago.setEstado("Completado");
        pagoRepository.save(pago);

        // Actualizar estado de reserva
        Reserva reserva = pago.getReserva();
        reserva.setEstado("Confirmada");
        reservaRepository.save(reserva);

        logger.info("Pago en efectivo confirmado: {}", idPago);
    }

    /**
     * Webhook para recibir notificaciones de MercadoPago
     * 
     * IMPLEMENTAR EN PRODUCCIÓN
     */
    public void procesarWebhookMercadoPago(String topic, Long resourceId) {
        logger.info("Webhook recibido - Topic: {}, Resource ID: {}", topic, resourceId);
        
        /*
         * IMPLEMENTACIÓN REAL:
         * 
         * if ("payment".equals(topic)) {
         *     Payment payment = Payment.findById(resourceId);
         *     
         *     // Buscar pago en BD y actualizar estado
         *     Pago pago = pagoRepository.findByTransaccionId("MP-" + payment.getId())
         *         .orElseThrow(() -> new BusinessException("Pago no encontrado"));
         *     
         *     pago.setEstado(mapearEstado(payment.getStatus()));
         *     pagoRepository.save(pago);
         *     
         *     // Actualizar reserva si es necesario
         *     if ("approved".equals(payment.getStatus())) {
         *         Reserva reserva = pago.getReserva();
         *         reserva.setEstado("Confirmada");
         *         reservaRepository.save(reserva);
         *     }
         * }
         */
    }

    /**
     * Obtiene la clave pública de MercadoPago para el frontend
     */
    public String getPublicKey() {
        return mercadopagoPublicKey;
    }
}
