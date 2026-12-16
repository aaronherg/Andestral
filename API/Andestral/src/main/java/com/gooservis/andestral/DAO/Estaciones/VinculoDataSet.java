package com.gooservis.andestral.DAO.Estaciones;

import java.sql.Timestamp;
import java.util.List;

public interface VinculoDataSet {
    void crearCodigo(Long empresaId, String codigoHash, Timestamp expira);

    Long empresaPorCodigo(String codigoHash);

    void consumir(String codigoHash);

    Long crearEstacion(Long empresaId, String nombre, String sistema, String motores, String tokenHash);

    Long[] estacionPorToken(String tokenHash);

    void marcar(Long estacionId, boolean conectada);

    void apagarTodas();

    void asignarProyectos(Long empresaId, Long estacionId, List<Long> proyectos);
}
