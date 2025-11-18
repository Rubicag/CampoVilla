package com.campovilla.repository;

import com.campovilla.model.TamañoCancha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TamañoCanchaRepository extends JpaRepository<TamañoCancha, Integer> {
    Optional<TamañoCancha> findByDescripcion(String descripcion);
}
