package com.gooservis.andestral.DAO.Equipo;

import com.gooservis.andestral.Models.Equipo.Rol;
import com.gooservis.andestral.Parameters.Equipo.RolAgregarParameters;
import java.util.List;

public interface RolDataSet {
    List<Rol> findAll(Long empresaId);

    Rol findById(Long empresaId, Long id);

    Long create(Long empresaId, RolAgregarParameters p, String actor);

    void update(Long empresaId, Long id, RolAgregarParameters p, String actor);

    void delete(Long empresaId, Long id, String actor);
}
