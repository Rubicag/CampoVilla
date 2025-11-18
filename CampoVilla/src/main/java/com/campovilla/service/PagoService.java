package com.campovilla.service;

import com.campovilla.model.Pago;
import com.campovilla.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PagoService {
    
    @Autowired
    private PagoRepository pagoRepository;
    
    public List<Pago> findAll() {
        return pagoRepository.findAll();
    }
    
    public Optional<Pago> findById(Integer id) {
        return pagoRepository.findById(id);
    }
    
    public Pago save(Pago pago) {
        // Establecer fecha actual si no existe
        if (pago.getFechaPago() == null) {
            pago.setFechaPago(new Timestamp(System.currentTimeMillis()));
        }
        // Establecer estado por defecto
        if (pago.getEstado() == null || pago.getEstado().isEmpty()) {
            pago.setEstado("Pendiente");
        }
        return pagoRepository.save(pago);
    }
    
    public void deleteById(Integer id) {
        pagoRepository.deleteById(id);
    }
    
    public List<Pago> findByReserva(Integer idReserva) {
        return pagoRepository.findByReserva_Id(idReserva);
    }
    
    public List<Pago> findByEstado(String estado) {
        return pagoRepository.findByEstado(estado);
    }
}
