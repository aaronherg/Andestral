package com.gooservis.andestral.DAO.Equipo;

import com.gooservis.andestral.Models.Equipo.Regla;
import com.gooservis.andestral.Parameters.Equipo.ReglaAgregarParameters;
import java.util.List;

public interface ReglaDataSet {
    List<Regla> findAll(Long empresaId);

    Regla findById(Long empresaId, Long id);

    Long create(Long empresaId, ReglaAgregarParameters p, String actor);

    void update(Long empresaId, Long id, ReglaAgregarParameters p, String actor);

    void delete(Long empresaId, Long id, String actor);
}
