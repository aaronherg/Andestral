package com.gooservis.andestral.DAO.Estaciones;

import com.gooservis.andestral.Models.Estaciones.Estacion;
import com.gooservis.andestral.Parameters.Estaciones.EstacionAgregarParameters;
import java.util.List;

public interface EstacionDataSet {
    List<Estacion> findAll(Long empresaId);

    Estacion findById(Long empresaId, Long id);

    Long create(Long empresaId, EstacionAgregarParameters p, String actor);

    void update(Long empresaId, Long id, EstacionAgregarParameters p, String actor);

    void delete(Long empresaId, Long id, String actor);
}
