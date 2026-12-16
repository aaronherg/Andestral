package com.gooservis.andestral.DAO.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Tarea;
import com.gooservis.andestral.Parameters.Proyectos.TareaAgregarParameters;
import java.util.List;

public interface TareaDataSet {
    List<Tarea> findAll(Long empresaId);

    Tarea findById(Long empresaId, Long id);

    Long create(Long empresaId, TareaAgregarParameters p, String actor);

    void update(Long empresaId, Long id, TareaAgregarParameters p, String actor);

    void delete(Long empresaId, Long id, String actor);
}
