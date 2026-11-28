package com.vidacruz.asistente.infrastructure.config;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;

@RestControllerAdvice
public class ExceptionHandler {

    @org.springframework.web.bind.annotation.ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorResponse> manejarRespuestaConEstado(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
                .body(new ErrorResponse(error.getReason()));
    }

    record ErrorResponse(String mensaje) { }
}
