package com.gooservis.andestral.Services.Conector;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public interface OrdenesService {

    record Orden(String ordenId, String tipo, Map<String, Object> datos) {
    }

    Map<String, Object> ejecutar(Long empresaId, Long estacionId, String tipo, Map<String, Object> datos, int segundos);

    Map<String, Object> ejecutar(Long empresaId, Long estacionId, String tipo, Map<String, Object> datos, int segundos, Consumer<String> parcial);

    boolean parcial(String token, String ordenId, String texto);

    List<Orden> recoger(String token);

    void resultado(String token, String ordenId, boolean correcto, Map<String, Object> datos);

    Map<String, Object> credencial(String token);

    List<Map<String, Object>> proyectos(String token);

    boolean conectada(Long estacionId);
}
