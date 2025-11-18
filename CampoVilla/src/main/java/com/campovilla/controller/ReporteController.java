package com.campovilla.controller;

import com.campovilla.dto.ReporteDTO;
import com.campovilla.service.ReporteService;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/reporte")
public class ReporteController {
    
    private static final Logger logger = LoggerFactory.getLogger(ReporteController.class);
    
    @Autowired
    private ReporteService reporteService;
    
    @GetMapping
    public String index(Model model) {
        List<ReporteDTO> reportes = reporteService.generarReporteCompleto();
        
        // Calcular estadísticas
        BigDecimal ingresosTotales = reportes.stream()
            .map(ReporteDTO::getMonto)
            .filter(monto -> monto != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long pagosCompletados = reportes.stream()
            .filter(r -> "Completado".equals(r.getEstadoPago()))
            .count();
        
        model.addAttribute("reportes", reportes);
        model.addAttribute("ingresosTotales", ingresosTotales);
        model.addAttribute("pagosCompletados", pagosCompletados);
        
        return "reporte";
    }
    
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<?> generarReporte() {
        try {
            logger.info("📊 Solicitud de reporte recibida");
            List<ReporteDTO> reportes = reporteService.generarReporteCompleto();
            logger.info("✅ Reporte generado con {} registros", reportes.size());
            return ResponseEntity.ok(reportes);
        } catch (Exception e) {
            logger.error("❌ Error al generar reporte: ", e);
            // Devolver lista vacía en lugar de error 500
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    
    @GetMapping("/exportar-pdf")
    public ResponseEntity<byte[]> exportarPDF() {
        try {
            List<ReporteDTO> reportes = reporteService.generarReporteCompleto();
            
            // Calcular estadísticas
            BigDecimal ingresosTotales = reportes.stream()
                .map(ReporteDTO::getMonto)
                .filter(monto -> monto != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            long pagosCompletados = reportes.stream()
                .filter(r -> "Completado".equals(r.getEstadoPago()))
                .count();
            
            // Crear documento PDF en memoria
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            // Colores personalizados
            DeviceRgb primaryColor = new DeviceRgb(102, 126, 234);
            
            // Título del reporte
            Paragraph title = new Paragraph("REPORTE DE RESERVAS Y PAGOS")
                .setFontSize(24)
                .setBold()
                .setFontColor(primaryColor)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(10);
            document.add(title);
            
            // Subtítulo con fecha
            Paragraph subtitle = new Paragraph("Campo Villa - Sistema de Gestión")
                .setFontSize(14)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(5);
            document.add(subtitle);
            
            Paragraph fecha = new Paragraph("Generado: " + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
            document.add(fecha);
            
            // Estadísticas en tabla de resumen
            float[] statsColumnWidths = {1, 1, 1};
            Table statsTable = new Table(UnitValue.createPercentArray(statsColumnWidths))
                .useAllAvailableWidth()
                .setMarginBottom(20);
            
            // Headers de estadísticas
            statsTable.addCell(createHeaderCell("Total Reservas"));
            statsTable.addCell(createHeaderCell("Ingresos Totales"));
            statsTable.addCell(createHeaderCell("Pagos Completados"));
            
            // Valores de estadísticas
            statsTable.addCell(createStatsCell(String.valueOf(reportes.size())));
            statsTable.addCell(createStatsCell("S/ " + String.format("%.2f", ingresosTotales)));
            statsTable.addCell(createStatsCell(String.valueOf(pagosCompletados)));
            
            document.add(statsTable);
            
            // Separador
            document.add(new Paragraph("\n"));
            
            // Tabla de detalle de transacciones
            Paragraph tableTitle = new Paragraph("Detalle de Transacciones")
                .setFontSize(16)
                .setBold()
                .setMarginBottom(10);
            document.add(tableTitle);
            
            float[] columnWidths = {1, 2, 2, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f};
            Table table = new Table(UnitValue.createPercentArray(columnWidths))
                .useAllAvailableWidth();
            
            // Headers de tabla
            table.addHeaderCell(createTableHeaderCell("ID Reserva"));
            table.addHeaderCell(createTableHeaderCell("Usuario"));
            table.addHeaderCell(createTableHeaderCell("Cancha"));
            table.addHeaderCell(createTableHeaderCell("Fecha"));
            table.addHeaderCell(createTableHeaderCell("Estado Reserva"));
            table.addHeaderCell(createTableHeaderCell("Monto"));
            table.addHeaderCell(createTableHeaderCell("Método Pago"));
            table.addHeaderCell(createTableHeaderCell("Estado Pago"));
            
            // Filas de datos
            for (ReporteDTO reporte : reportes) {
                table.addCell(createTableCell("#" + reporte.getReservaId()));
                table.addCell(createTableCell(reporte.getUsuario() != null ? reporte.getUsuario() : "N/A"));
                table.addCell(createTableCell(reporte.getCancha() != null ? reporte.getCancha() : "N/A"));
                table.addCell(createTableCell(reporte.getFecha() != null ? reporte.getFecha() : "N/A"));
                table.addCell(createTableCell(reporte.getEstadoReserva() != null ? reporte.getEstadoReserva() : "N/A"));
                table.addCell(createTableCell(reporte.getMonto() != null ? 
                    "S/ " + String.format("%.2f", reporte.getMonto()) : "S/ 0.00"));
                table.addCell(createTableCell(reporte.getMetodoPago() != null ? reporte.getMetodoPago() : "N/A"));
                table.addCell(createTableCell(reporte.getEstadoPago() != null ? reporte.getEstadoPago() : "N/A"));
            }
            
            document.add(table);
            
            // Footer
            Paragraph footer = new Paragraph("\n\nReporte generado automáticamente por Campo Villa")
                .setFontSize(8)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY);
            document.add(footer);
            
            document.close();
            
            // Preparar respuesta HTTP
            byte[] pdfBytes = baos.toByteArray();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "reporte_campovilla_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + 
                ".pdf");
            headers.setContentLength(pdfBytes.length);
            
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // Métodos auxiliares para crear celdas con estilos
    private Cell createHeaderCell(String text) {
        return new Cell()
            .add(new Paragraph(text).setBold().setFontSize(12))
            .setBackgroundColor(new DeviceRgb(102, 126, 234))
            .setFontColor(ColorConstants.WHITE)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(10);
    }
    
    private Cell createStatsCell(String text) {
        return new Cell()
            .add(new Paragraph(text).setBold().setFontSize(18))
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(15)
            .setBackgroundColor(new DeviceRgb(249, 250, 251));
    }
    
    private Cell createTableHeaderCell(String text) {
        return new Cell()
            .add(new Paragraph(text).setBold().setFontSize(9))
            .setBackgroundColor(new DeviceRgb(243, 244, 246))
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(8);
    }
    
    private Cell createTableCell(String text) {
        return new Cell()
            .add(new Paragraph(text).setFontSize(8))
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(6);
    }
}
