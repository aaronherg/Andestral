package com.gooservis.andestral.DAO.Estaciones;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

public interface VinculoDataSet {
    void crearCodigo(Long empresaId, String codigoHash, Timestamp expira);

    Long empresaPorCodigo(String codigoHash);

    void consumir(String codigoHash);

    Long crearEstacion(Long empresaId, String nombre, String sistema, String motores, String tokenHash);

    Long[] estacionPorToken(String tokenHash);

    void marcar(Long estacionId, boolean conectada);

    void apagarTodas();
    String estacionUuid(Long estacionId);
    List<Map<String, Object>> proyectos(Long estacionId);

    void asignarProyectos(Long empresaId, Long estacionId, List<Long> proyectos);
}
