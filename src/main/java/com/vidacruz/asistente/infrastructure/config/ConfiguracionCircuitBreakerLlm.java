package com.vidacruz.asistente.infrastructure.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ConfiguracionCircuitBreakerLlm {
    public static final String NOMBRE_CIRCUITO = "proveedorLlm";

    @Bean(NOMBRE_CIRCUITO)
    CircuitBreaker circuitBreakerLlm() {
        CircuitBreakerConfig configuracion = CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(3)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .permittedNumberOfCallsInHalfOpenState(1)
                .build();
        return CircuitBreaker.of(NOMBRE_CIRCUITO, configuracion);
    }
}
