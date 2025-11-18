package com.campovilla.service;

import com.campovilla.model.Cancha;
import com.campovilla.repository.CanchaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CanchaService {
    
    @Autowired
    private CanchaRepository canchaRepository;
    
    public List<Cancha> findAll() {
        return canchaRepository.findAll();
    }
    
    public Optional<Cancha> findById(Integer id) {
        return canchaRepository.findById(id);
    }
    
    public Cancha save(Cancha cancha) {
        // Establecer estado por defecto si no existe
        if (cancha.getEstado() == null || cancha.getEstado().isEmpty()) {
            cancha.setEstado("Disponible");
        }
        return canchaRepository.save(cancha);
    }
    
    public void deleteById(Integer id) {
        canchaRepository.deleteById(id);
    }
    
    public List<Cancha> findByEstado(String estado) {
        return canchaRepository.findByEstado(estado);
    }
}
