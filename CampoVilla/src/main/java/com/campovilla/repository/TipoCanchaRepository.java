package com.campovilla.repository;

import com.campovilla.model.TipoCancha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TipoCanchaRepository extends JpaRepository<TipoCancha, Integer> {
    Optional<TipoCancha> findByNombre(String nombre);
}
