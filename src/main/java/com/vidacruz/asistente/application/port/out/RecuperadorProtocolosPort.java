package com.vidacruz.asistente.application.port.out;

import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import java.util.List;

public interface RecuperadorProtocolosPort {
    List<FragmentoProtocolo> recuperar(String pregunta);
}
