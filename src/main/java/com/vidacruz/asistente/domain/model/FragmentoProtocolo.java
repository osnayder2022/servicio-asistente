package com.vidacruz.asistente.domain.model;

import java.util.Objects;

public record FragmentoProtocolo(String protocolo, String seccion, String contenido) {
    public FragmentoProtocolo {
        Objects.requireNonNull(protocolo, "protocolo es obligatorio");
        Objects.requireNonNull(seccion, "seccion es obligatoria");
        Objects.requireNonNull(contenido, "contenido es obligatorio");
    }
}
