package com.campovilla.controller;

import com.campovilla.model.Pago;
import com.campovilla.service.PagoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/pago")
public class PagoController {
    
    @Autowired
    private PagoService pagoService;
    
    @GetMapping
    public String index(Model model) {
        model.addAttribute("pagos", pagoService.findAll());
        return "pago";
    }
    
    // API REST endpoints
    @GetMapping("/api")
    @ResponseBody
    public List<Pago> listar() {
        return pagoService.findAll();
    }
    
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Pago> obtenerPorId(@PathVariable Integer id) {
        return pagoService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<?> crear(@RequestBody Pago pago) {
        try {
            Pago nuevoPago = pagoService.save(pago);
            return ResponseEntity.ok(nuevoPago);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear el pago: " + e.getMessage());
        }
    }
    
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Pago> actualizar(@PathVariable Integer id, @RequestBody Pago pago) {
        try {
            if (!pagoService.findById(id).isPresent()) {
                return ResponseEntity.notFound().build();
            }
            pago.setId(id);
            Pago pagoActualizado = pagoService.save(pago);
            return ResponseEntity.ok(pagoActualizado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            pagoService.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/api/reserva/{idReserva}")
    @ResponseBody
    public List<Pago> listarPorReserva(@PathVariable Integer idReserva) {
        return pagoService.findByReserva(idReserva);
    }
    
    @GetMapping("/api/estado/{estado}")
    @ResponseBody
    public List<Pago> listarPorEstado(@PathVariable String estado) {
        return pagoService.findByEstado(estado);
    }
}
