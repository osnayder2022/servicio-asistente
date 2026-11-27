package com.vidacruz.asistente.infrastructure.rag;

import com.vidacruz.asistente.application.port.out.RecuperadorProtocolosPort;
import com.vidacruz.asistente.domain.model.FragmentoProtocolo;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Recuperador RAG determinista: no entrega contexto si no hay coincidencia significativa. */
@Component
public class RecuperadorCorpusLocal implements RecuperadorProtocolosPort {
    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");
    private static final Pattern DIACRITICOS = Pattern.compile("\\p{M}");
    private static final Set<String> STOP_WORDS = Set.of("de", "la", "el", "los", "las", "y", "o", "en", "a", "para", "con", "un", "una", "que", "por", "del", "al", "como", "es", "se", "mi", "su", "primera");
    private static final int COINCIDENCIAS_MINIMAS = 1;
    private final List<FragmentoProtocolo> fragmentos;

    public RecuperadorCorpusLocal() throws IOException {
        String corpus = repararCodificacion(new ClassPathResource("corpus.txt").getContentAsString(StandardCharsets.UTF_8));
        this.fragmentos = Arrays.stream(corpus.split("\\R\\s*\\R"))
                .map(this::aFragmento).toList();
    }

    @Override
    public List<FragmentoProtocolo> recuperar(String pregunta) {
        Set<String> consulta = terminos(pregunta);
        return fragmentos.stream()
                .map(f -> new Resultado(f, coincidencias(consulta, terminos(f.contenido()))))
                .filter(r -> r.puntaje() >= COINCIDENCIAS_MINIMAS)
                .sorted(Comparator.comparingInt(Resultado::puntaje).reversed())
                .limit(2)
                .map(Resultado::fragmento)
                .toList();
    }

    private FragmentoProtocolo aFragmento(String bloque) {
        String[] lineas = bloque.strip().split("\\R", 2);
        String encabezado = lineas[0].strip();
        String protocolo = encabezado.split("\\s+", 2)[0];
        String seccion = encabezado.substring(protocolo.length()).replaceFirst("^[—-]\\s*", "").strip();
        return new FragmentoProtocolo(protocolo, seccion, bloque.strip());
    }

    private int coincidencias(Set<String> uno, Set<String> otro) {
        return (int) uno.stream().filter(otro::contains).count();
    }

    private Set<String> terminos(String texto) {
        return Arrays.stream(normalizar(texto).split("[^a-z0-9]+"))
                .filter(t -> t.length() >= 3 && !STOP_WORDS.contains(t))
                .collect(Collectors.toSet());
    }

    private String normalizar(String texto) {
        return DIACRITICOS.matcher(Normalizer.normalize(texto, Normalizer.Form.NFD))
                .replaceAll("").toLowerCase(Locale.ROOT);
    }

    private String repararCodificacion(String texto) {
        if (!texto.contains("Ã") && !texto.contains("â")) {
            return texto;
        }
        return new String(texto.getBytes(WINDOWS_1252), StandardCharsets.UTF_8);
    }

    private record Resultado(FragmentoProtocolo fragmento, int puntaje) { }
}
