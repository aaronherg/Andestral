package com.gooservis.andestral.DAO.Motores;

import com.gooservis.andestral.Models.Motores.Motor;
import com.gooservis.andestral.Parameters.Motores.MotorParameters;
import java.math.BigDecimal;
import java.util.List;

public interface MotorDataSet {
    void crearCatalogo(Long empresaId, List<String> codigos, String actor);

    List<Motor> findAll(Long empresaId);

    Motor findByCodigo(Long empresaId, String codigo);

    void guardar(Long empresaId, MotorParameters p, String claveCifrada, String pista, String actor);

    void guardarModelos(Long empresaId, String codigo, List<String> modelos);
    void desconectar(Long empresaId, String codigo, String actor);

    void sumarGasto(Long empresaId, String codigo, BigDecimal costo);
}
