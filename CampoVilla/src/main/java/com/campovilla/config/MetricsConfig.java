package com.campovilla.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de métricas personalizadas con Micrometer
 * 
 * Métricas disponibles:
 * - reservas.creadas.total
 * - reservas.canceladas.total
 * - pagos.completados.total
 * - pagos.monto.total
 * - usuarios.registrados.total
 * - reservas.duracion
 */
@Configuration
public class MetricsConfig {

    @Bean
    public Counter reservasCreadasCounter(MeterRegistry registry) {
        return Counter.builder("reservas.creadas.total")
                .description("Total de reservas creadas")
                .tag("tipo", "reserva")
                .register(registry);
    }

    @Bean
    public Counter reservasCanceladasCounter(MeterRegistry registry) {
        return Counter.builder("reservas.canceladas.total")
                .description("Total de reservas canceladas")
                .tag("tipo", "reserva")
                .register(registry);
    }

    @Bean
    public Counter pagosCompletadosCounter(MeterRegistry registry) {
        return Counter.builder("pagos.completados.total")
                .description("Total de pagos completados")
                .tag("tipo", "pago")
                .register(registry);
    }

    @Bean
    public Counter usuariosRegistradosCounter(MeterRegistry registry) {
        return Counter.builder("usuarios.registrados.total")
                .description("Total de usuarios registrados")
                .tag("tipo", "usuario")
                .register(registry);
    }

    @Bean
    public Timer reservasDuracionTimer(MeterRegistry registry) {
        return Timer.builder("reservas.duracion")
                .description("Duración de procesamiento de reservas")
                .tag("tipo", "performance")
                .register(registry);
    }
}
