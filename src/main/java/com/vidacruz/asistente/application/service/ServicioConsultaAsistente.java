package com.vidacruz.asistente.application.service;

import com.vidacruz.asistente.application.port.in.ConsultarAsistenteUseCase;
import com.vidacruz.asistente.application.port.out.GeneradorRespuestaPort;
import com.vidacruz.asistente.application.port.out.RecuperadorProtocolosPort;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.domain.model.RespuestaAsistente;
import java.util.List;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ServicioConsultaAsistente implements ConsultarAsistenteUseCase {
    private final RecuperadorProtocolosPort recuperador;
    private final GeneradorRespuestaPort generador;

    public ServicioConsultaAsistente(RecuperadorProtocolosPort recuperador, GeneradorRespuestaPort generador) {
        this.recuperador = recuperador;
        this.generador = generador;
    }

    @Override
    public Mono<RespuestaAsistente> consultar(String pregunta) {
        return Mono.fromSupplier(() -> recuperador.recuperar(pregunta))
                .flatMap(fragmentos -> responder(pregunta, fragmentos));
    }

    private Mono<RespuestaAsistente> responder(String pregunta, List<FragmentoProtocolo> fragmentos) {
        if (fragmentos.isEmpty()) {
            return Mono.just(RespuestaAsistente.sinProtocolo());
        }
        return generador.generar(pregunta, fragmentos)
                .map(respuesta -> new RespuestaAsistente(respuesta, fragmentos));
    }
}
