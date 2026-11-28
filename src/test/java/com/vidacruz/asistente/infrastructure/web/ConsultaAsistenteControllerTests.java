package com.vidacruz.asistente.infrastructure.web;

import com.vidacruz.asistente.application.port.out.GeneradorRespuestaPort;
import com.vidacruz.asistente.application.service.ServicioConsultaAsistente;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import com.vidacruz.asistente.infrastructure.rag.RecuperadorCorpusLocal;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.core.publisher.Mono;

@WebFluxTest(ConsultaAsistenteController.class)
@Import({ServicioConsultaAsistente.class, RecuperadorCorpusLocal.class, ConsultaAsistenteControllerTests.GeneradorDePrueba.class})
class ConsultaAsistenteControllerTests {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void respondeCrisisHipertensivaConProtocolo001YFuente() {
        consultar("¿Cuáles son las medidas iniciales ante una crisis hipertensiva?")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.respuesta").value(respuesta ->
                        org.assertj.core.api.Assertions.assertThat(respuesta.toString())
                                .contains("25% en la primera hora"))
                .jsonPath("$.fuentes[0].protocolo").isEqualTo("PROTO-001")
                .jsonPath("$.fuentes[0].seccion").value(seccion ->
                        org.assertj.core.api.Assertions.assertThat(seccion.toString())
                                .contains("Crisis Hipertensiva"));
    }

    @Test
    void respondeSepsisConProtocolo002YFuente() {
        consultar("¿Cuándo se administra el primer antibiótico en sepsis?")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.respuesta").value(respuesta ->
                        org.assertj.core.api.Assertions.assertThat(respuesta.toString())
                                .contains("amplio espectro en la primera hora"))
                .jsonPath("$.fuentes[0].protocolo").isEqualTo("PROTO-002")
                .jsonPath("$.fuentes[0].seccion").value(seccion ->
                        org.assertj.core.api.Assertions.assertThat(seccion.toString())
                                .contains("Sepsis"));
    }

    @Test
    void rechazaPreguntaSinProtocoloSinGenerarContenidoClinico() {
        consultar("¿Cuál es el tratamiento de primera línea para la diabetes tipo 2?")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.respuesta")
                .isEqualTo("No existe un protocolo disponible para la pregunta realizada.")
                .jsonPath("$.fuentes").isArray()
                .jsonPath("$.fuentes").isEmpty();
    }

    @Test
    void devuelve503ConMensajeClaroCuandoElProveedorLlmFalla() {
        consultar("crisis hipertensiva simular fallo")
                .expectStatus().isEqualTo(503)
                .expectBody()
                .jsonPath("$.mensaje")
                .isEqualTo("El proveedor de LLM no está disponible. Intente nuevamente más tarde.");
    }

    private WebTestClient.ResponseSpec consultar(String pregunta) {
        return webTestClient.post().uri("/asistente/consulta")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new ConsultaAsistenteController.ConsultaRequest(pregunta))
                .exchange();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class GeneradorDePrueba {
        @Bean
        GeneradorRespuestaPort generadorRespuestaPort() {
            return (pregunta, contexto) -> pregunta.contains("simular fallo")
                    ? Mono.error(new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "El proveedor de LLM no está disponible. Intente nuevamente más tarde."))
                    : Mono.just(contexto.stream()
                    .map(FragmentoProtocolo::contenido)
                    .reduce("", (primero, siguiente) -> primero + "\n" + siguiente));
        }
    }
}
