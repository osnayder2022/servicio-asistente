package com.vidacruz.asistente.application.port.in;

import com.vidacruz.asistente.domain.model.RespuestaAsistente;
import reactor.core.publisher.Mono;

public interface ConsultarAsistenteUseCase {
    Mono<RespuestaAsistente> consultar(String pregunta);
}
