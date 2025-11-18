package com.campovilla.actuator;

import com.campovilla.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * Health Indicator personalizado para la base de datos
 */
@Component("database")
public class DatabaseHealthIndicator implements HealthIndicator {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public Health health() {
        try {
            // Verificar conexión a la base de datos
            try (Connection connection = dataSource.getConnection()) {
                if (connection.isValid(1)) {
                    long totalReservas = reservaRepository.count();
                    long totalUsuarios = usuarioRepository.count();

                    return Health.up()
                            .withDetail("database", "MySQL")
                            .withDetail("status", "Connected")
                            .withDetail("totalReservas", totalReservas)
                            .withDetail("totalUsuarios", totalUsuarios)
                            .build();
                }
            }
            return Health.down()
                    .withDetail("database", "MySQL")
                    .withDetail("error", "Connection invalid")
                    .build();

        } catch (Exception e) {
            return Health.down()
                    .withDetail("database", "MySQL")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
