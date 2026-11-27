package com.vidacruz.asistente.domain.model;

import java.util.List;

public record RespuestaAsistente(String respuesta, List<FragmentoProtocolo> fuentes) {
    public static RespuestaAsistente sinProtocolo() {
        return new RespuestaAsistente(
                "No existe un protocolo disponible para la pregunta realizada.", List.of());
    }
}
