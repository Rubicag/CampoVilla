package com.campovilla.service;

import com.campovilla.dto.ReporteDTO;
import com.campovilla.model.Pago;
import com.campovilla.model.Reserva;
import com.campovilla.repository.PagoRepository;
import com.campovilla.repository.ReservaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReporteService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReporteService.class);
    
    @Autowired
    private ReservaRepository reservaRepository;
    
    @Autowired
    private PagoRepository pagoRepository;
    
    @Transactional(readOnly = true)
    public List<ReporteDTO> generarReporteCompleto() {
        logger.info("🔍 Iniciando generación de reporte completo");
        List<ReporteDTO> reportes = new ArrayList<>();
        
        try {
            List<Reserva> reservas = reservaRepository.findAll();
            logger.info("📊 Total de reservas encontradas: {}", reservas.size());
            
            for (Reserva reserva : reservas) {
                try {
                    List<Pago> pagos = pagoRepository.findByReserva_Id(reserva.getId());
                    
                    // Convertir fechas de manera segura
                    String fechaStr = "N/A";
                    if (reserva.getFechaReserva() != null) {
                        fechaStr = reserva.getFechaReserva().toString(); // java.sql.Date ya tiene formato yyyy-MM-dd
                    }
                    
                    String horaStr = "N/A";
                    if (reserva.getHoraInicio() != null) {
                        horaStr = reserva.getHoraInicio().toString(); // java.sql.Time ya tiene formato HH:mm:ss
                    }
                    
                    if (pagos.isEmpty()) {
                        // Reserva sin pago
                        ReporteDTO dto = new ReporteDTO(
                            reserva.getId(),
                            reserva.getUsuario() != null ? reserva.getUsuario().getNombre() : "N/A",
                            reserva.getCancha() != null ? reserva.getCancha().getNombre() : "N/A",
                            fechaStr,
                            horaStr,
                            reserva.getEstado() != null ? reserva.getEstado() : "Pendiente",
                            null,
                            null,
                            "Sin pago",
                            "Pendiente"
                        );
                        reportes.add(dto);
                    } else {
                        // Reserva con pagos
                        for (Pago pago : pagos) {
                            ReporteDTO dto = new ReporteDTO(
                                reserva.getId(),
                                reserva.getUsuario() != null ? reserva.getUsuario().getNombre() : "N/A",
                                reserva.getCancha() != null ? reserva.getCancha().getNombre() : "N/A",
                                fechaStr,
                                horaStr,
                                reserva.getEstado() != null ? reserva.getEstado() : "Pendiente",
                                pago.getId(),
                                pago.getMonto(),
                                pago.getMetodoPago(),
                                pago.getEstado() != null ? pago.getEstado() : "Pendiente"
                            );
                            reportes.add(dto);
                        }
                    }
                } catch (Exception e) {
                    logger.error("❌ Error procesando reserva ID {}: {}", reserva.getId(), e.getMessage());
                }
            }
            
            logger.info("✅ Reporte generado exitosamente con {} registros", reportes.size());
            
        } catch (Exception e) {
            logger.error("❌ Error crítico al generar reporte: ", e);
            throw new RuntimeException("Error al generar reporte", e);
        }
        
        return reportes;
    }
}
