package com.gooservis.andestral.DAO.Permisos;

import com.gooservis.andestral.Models.Permisos.Autorizacion;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionAgregarParameters;
import java.util.List;

public interface AutorizacionDataSet {
    List<Autorizacion> findAll(Long empresaId);

    Autorizacion findById(Long empresaId, Long id);

    Long create(Long empresaId, AutorizacionAgregarParameters p, String actor);

    void update(Long empresaId, Long id, AutorizacionAgregarParameters p, String actor);

    void delete(Long empresaId, Long id, String actor);
}
