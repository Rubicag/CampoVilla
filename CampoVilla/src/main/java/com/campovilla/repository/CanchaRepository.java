package com.campovilla.repository;

import com.campovilla.model.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CanchaRepository extends JpaRepository<Cancha, Integer> {
    List<Cancha> findByEstado(String estado);
    List<Cancha> findByTipoCancha_Id(Integer idTipoCancha);
    
    // Queries para métricas del dashboard
    Long countByEstado(String estado);
}
