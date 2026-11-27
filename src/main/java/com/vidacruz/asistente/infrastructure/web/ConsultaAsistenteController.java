package com.vidacruz.asistente.infrastructure.web;

import com.vidacruz.asistente.application.port.in.ConsultarAsistenteUseCase;
import com.vidacruz.asistente.domain.model.RespuestaAsistente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/asistente", produces = MediaType.APPLICATION_JSON_VALUE)
public class ConsultaAsistenteController {
    private final ConsultarAsistenteUseCase consultarAsistente;

    public ConsultaAsistenteController(ConsultarAsistenteUseCase consultarAsistente) {
        this.consultarAsistente = consultarAsistente;
    }

    @PostMapping(path = "/consulta", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ConsultaResponse> consultar(@Valid @RequestBody ConsultaRequest request) {
        return consultarAsistente.consultar(request.pregunta()).map(ConsultaResponse::from);
    }

    public record ConsultaRequest(@NotBlank(message = "pregunta es obligatoria") String pregunta) { }
    public record ConsultaResponse(String respuesta, List<FuenteResponse> fuentes) {
        static ConsultaResponse from(RespuestaAsistente respuesta) {
            return new ConsultaResponse(respuesta.respuesta(), respuesta.fuentes().stream()
                    .map(f -> new FuenteResponse(f.protocolo(), f.seccion())).toList());
        }
    }
    public record FuenteResponse(String protocolo, String seccion) { }
}
