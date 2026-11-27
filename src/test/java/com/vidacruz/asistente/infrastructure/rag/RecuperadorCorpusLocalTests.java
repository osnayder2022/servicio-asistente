package com.vidacruz.asistente.infrastructure.rag;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RecuperadorCorpusLocalTests {

    private final RecuperadorCorpusLocal recuperador = new RecuperadorCorpusLocal();

    RecuperadorCorpusLocalTests() throws Exception {
    }

    @Test
    void recuperaElProtocoloDeSepsis() {
        var resultado = recuperador.recuperar("¿Cuáles son los criterios qSOFA en sepsis?");

        assertThat(resultado).extracting(f -> f.protocolo()).contains("PROTO-002");
    }

    @Test
    void noEntregaContextoParaUnaPreguntaSinProtocolo() {
        assertThat(recuperador.recuperar("¿Cómo se trata una fractura de fémur?")).isEmpty();
    }
}
