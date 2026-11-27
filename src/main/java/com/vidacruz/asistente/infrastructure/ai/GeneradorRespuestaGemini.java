package com.vidacruz.asistente.infrastructure.ai;

import com.vidacruz.asistente.application.port.out.GeneradorRespuestaPort;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class GeneradorRespuestaGemini implements GeneradorRespuestaPort {
    private static final String INSTRUCCION = """
            Eres un asistente clínico. Responde en español y usa exclusivamente los protocolos
            proporcionados como contexto. No inventes datos, recomendaciones ni fuentes. Sé conciso.
            Si el contexto no permite responder, di exactamente: No existe un protocolo disponible para la pregunta realizada.
            """;
    private final ObjectProvider<ChatModel> chatModel;

    public GeneradorRespuestaGemini(ObjectProvider<ChatModel> chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public Mono<String> generar(String pregunta, List<FragmentoProtocolo> contexto) {
        ChatModel modelo = chatModel.getIfAvailable();
        if (modelo == null) {
            return Mono.error(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Gemini no está configurado. Defina GEMINI_API_KEY para consultar protocolos relevantes."));
        }
        String protocolos = contexto.stream().map(FragmentoProtocolo::contenido)
                .reduce("", (a, b) -> a + "\n\n" + b);
        return Mono.fromCallable(() -> ChatClient.builder(modelo).build().prompt()
                        .system(INSTRUCCION)
                        .user(u -> u.text("Pregunta: {pregunta}\n\nProtocolos:\n{protocolos}")
                                .param("pregunta", pregunta).param("protocolos", protocolos))
                        .call().content())
                .subscribeOn(Schedulers.boundedElastic());
    }
}
