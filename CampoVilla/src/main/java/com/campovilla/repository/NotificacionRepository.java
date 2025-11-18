package com.campovilla.repository;

import com.campovilla.model.Notificacion;
import com.campovilla.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {
    
    List<Notificacion> findByUsuarioOrderByFechaEnvioDesc(Usuario usuario);
    
    List<Notificacion> findByUsuarioAndLeidaOrderByFechaEnvioDesc(Usuario usuario, Boolean leida);
    
    List<Notificacion> findByEnviadaOrderByFechaEnvioAsc(Boolean enviada);
    
    Long countByUsuarioAndLeida(Usuario usuario, Boolean leida);
}
