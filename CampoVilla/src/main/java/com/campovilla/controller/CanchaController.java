package com.campovilla.controller;

import com.campovilla.model.Cancha;
import com.campovilla.model.TipoCancha;
import com.campovilla.model.TamañoCancha;
import com.campovilla.repository.TipoCanchaRepository;
import com.campovilla.repository.TamañoCanchaRepository;
import com.campovilla.service.CanchaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/cancha")
public class CanchaController {
    
    @Autowired
    private CanchaService canchaService;
    
    @Autowired
    private TipoCanchaRepository tipoCanchaRepository;
    
    @Autowired
    private TamañoCanchaRepository tamañoCanchaRepository;
    
    @GetMapping
    public String index(Model model) {
        model.addAttribute("canchas", canchaService.findAll());
        return "cancha";
    }
    
    // API REST endpoints
    @GetMapping("/api")
    @ResponseBody
    public List<Cancha> listar() {
        return canchaService.findAll();
    }
    
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<?> crear(@RequestBody Cancha cancha) {
        try {
            // Procesar TipoCancha si viene con nombre
            if (cancha.getTipoCancha() != null && cancha.getTipoCancha().getNombre() != null) {
                String nombreTipo = cancha.getTipoCancha().getNombre();
                TipoCancha tipo = tipoCanchaRepository.findByNombre(nombreTipo)
                    .orElseGet(() -> {
                        TipoCancha nuevoTipo = new TipoCancha();
                        nuevoTipo.setNombre(nombreTipo);
                        return tipoCanchaRepository.save(nuevoTipo);
                    });
                cancha.setTipoCancha(tipo);
            }
            
            // Procesar TamañoCancha si viene con descripción
            if (cancha.getTamanoCancha() != null && cancha.getTamanoCancha().getDescripcion() != null) {
                String descripcionTamano = cancha.getTamanoCancha().getDescripcion();
                TamañoCancha tamano = tamañoCanchaRepository.findByDescripcion(descripcionTamano)
                    .orElseGet(() -> {
                        TamañoCancha nuevoTamano = new TamañoCancha();
                        nuevoTamano.setDescripcion(descripcionTamano);
                        return tamañoCanchaRepository.save(nuevoTamano);
                    });
                cancha.setTamanoCancha(tamano);
            }
            
            Cancha nuevaCancha = canchaService.save(cancha);
            return ResponseEntity.ok(nuevaCancha);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear la cancha: " + e.getMessage());
        }
    }
    
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Cancha> obtenerPorId(@PathVariable Integer id) {
        return canchaService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Cancha cancha) {
        try {
            if (!canchaService.findById(id).isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            // Procesar TipoCancha si viene con nombre
            if (cancha.getTipoCancha() != null && cancha.getTipoCancha().getNombre() != null) {
                String nombreTipo = cancha.getTipoCancha().getNombre();
                TipoCancha tipo = tipoCanchaRepository.findByNombre(nombreTipo)
                    .orElseGet(() -> {
                        TipoCancha nuevoTipo = new TipoCancha();
                        nuevoTipo.setNombre(nombreTipo);
                        return tipoCanchaRepository.save(nuevoTipo);
                    });
                cancha.setTipoCancha(tipo);
            }
            
            // Procesar TamañoCancha si viene con descripción
            if (cancha.getTamanoCancha() != null && cancha.getTamanoCancha().getDescripcion() != null) {
                String descripcionTamano = cancha.getTamanoCancha().getDescripcion();
                TamañoCancha tamano = tamañoCanchaRepository.findByDescripcion(descripcionTamano)
                    .orElseGet(() -> {
                        TamañoCancha nuevoTamano = new TamañoCancha();
                        nuevoTamano.setDescripcion(descripcionTamano);
                        return tamañoCanchaRepository.save(nuevoTamano);
                    });
                cancha.setTamanoCancha(tamano);
            }
            
            cancha.setId(id);
            Cancha canchaActualizada = canchaService.save(cancha);
            return ResponseEntity.ok(canchaActualizada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar la cancha: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            canchaService.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/api/disponibles")
    @ResponseBody
    public List<Cancha> listarDisponibles() {
        return canchaService.findByEstado("Disponible");
    }
}
