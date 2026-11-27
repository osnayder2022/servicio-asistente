package com.vidacruz.asistente.application.port.out;

import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import reactor.core.publisher.Mono;
import java.util.List;

public interface GeneradorRespuestaPort {
    Mono<String> generar(String pregunta, List<FragmentoProtocolo> contexto);
}
