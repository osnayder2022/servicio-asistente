package com.vidacruz.asistente.infrastructure.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.vidacruz.asistente.application.port.out.GeneradorRespuestaPort;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

class GeneradorRespuestaResilienteTests {

    @Test
    void devuelve503YAbreElCircuitoAnteFallosDelProveedor() {
        AtomicInteger invocaciones = new AtomicInteger();
        GeneradorRespuestaPort proveedorFallido = (pregunta, contexto) -> {
            return Mono.defer(() -> {
                invocaciones.incrementAndGet();
                return Mono.error(new IllegalStateException("Groq no disponible"));
            });
        };
        CircuitBreaker circuito = CircuitBreaker.of("prueba", CircuitBreakerConfig.custom()
                .slidingWindowSize(2)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .build());
        GeneradorRespuestaResiliente generador = new GeneradorRespuestaResiliente(proveedorFallido, circuito);
        List<FragmentoProtocolo> contexto = List.of(new FragmentoProtocolo("PROTO-001", "Sección", "Contenido"));

        assertFallback(generador, contexto);
        assertFallback(generador, contexto);

        assertThat(circuito.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertFallback(generador, contexto);
        assertThat(invocaciones).hasValue(2);
    }

    private void assertFallback(GeneradorRespuestaResiliente generador, List<FragmentoProtocolo> contexto) {
        assertThatThrownBy(() -> generador.generar("Pregunta", contexto).block())
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(error -> {
                    ResponseStatusException respuesta = (ResponseStatusException) error;
                    assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(respuesta.getReason()).contains("proveedor de LLM no está disponible");
                });
    }
}
