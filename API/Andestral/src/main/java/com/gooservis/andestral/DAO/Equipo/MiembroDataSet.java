package com.gooservis.andestral.DAO.Equipo;

import com.gooservis.andestral.Models.Equipo.Miembro;
import com.gooservis.andestral.Parameters.Equipo.MiembroAgregarParameters;
import java.util.List;

public interface MiembroDataSet {
    List<Miembro> findAll(Long empresaId);

    Miembro findById(Long empresaId, Long id);

    Long create(Long empresaId, MiembroAgregarParameters p, String actor);

    void update(Long empresaId, Long id, MiembroAgregarParameters p, String actor);

    void guardarVoz(Long empresaId, Long id, String voz);
    void delete(Long empresaId, Long id, String actor);
}
