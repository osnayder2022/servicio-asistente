package com.vidacruz.asistente.infrastructure.ai;

import com.vidacruz.asistente.application.port.out.GeneradorRespuestaPort;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.infrastructure.config.ConfiguracionCircuitBreakerLlm;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Component
@Primary
public class GeneradorRespuestaResiliente implements GeneradorRespuestaPort {
    private static final String MENSAJE_FALLBACK = "El proveedor de LLM no está disponible. Intente nuevamente más tarde.";
    private final GeneradorRespuestaPort delegado;
    private final CircuitBreaker circuitBreaker;

    public GeneradorRespuestaResiliente(
            @Qualifier("generadorRespuestaGroq") GeneradorRespuestaPort delegado,
            @Qualifier(ConfiguracionCircuitBreakerLlm.NOMBRE_CIRCUITO) CircuitBreaker circuitBreaker) {
        this.delegado = delegado;
        this.circuitBreaker = circuitBreaker;
    }

    @Override
    public Mono<String> generar(String pregunta, List<FragmentoProtocolo> contexto) {
        return delegado.generar(pregunta, contexto)
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .onErrorMap(error -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, MENSAJE_FALLBACK, error));
    }
}
