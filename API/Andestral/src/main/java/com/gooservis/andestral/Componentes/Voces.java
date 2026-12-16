package com.gooservis.andestral.Componentes;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class Voces {

    public record Voz(String id, String nombre, String genero, String acento) {
    }

    private final List<Voz> catalogo;

    public Voces(ObjectMapper json) {
        try (InputStream entrada = new ClassPathResource("defaults/voces.json").getInputStream()) {
            List<Voz> lista = new ArrayList<>();
            json.readTree(entrada).forEach(v -> lista.add(new Voz(v.path("id").asString(), v.path("nombre").asString(),
                    v.path("genero").asString(), v.path("acento").asString())));
            this.catalogo = List.copyOf(lista);
        } catch (IOException error) {
            throw new IllegalStateException("No fue posible leer el catálogo de voces", error);
        }
    }

    public List<Voz> catalogo() {
        return catalogo;
    }

    public boolean existe(String id) {
        return catalogo.stream().anyMatch(v -> v.id().equals(id));
    }

    public String libre(Collection<String> usadas) {
        return catalogo.stream().map(Voz::id).filter(id -> !usadas.contains(id)).findFirst()
                .orElseThrow(() -> new IllegalStateException("No quedan voces libres para otro agente."));
    }
}
