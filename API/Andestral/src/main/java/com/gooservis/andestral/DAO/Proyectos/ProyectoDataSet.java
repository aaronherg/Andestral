package com.gooservis.andestral.DAO.Proyectos;

import com.gooservis.andestral.Models.Proyectos.Proyecto;
import com.gooservis.andestral.Parameters.Proyectos.ProyectoAgregarParameters;
import java.util.List;

public interface ProyectoDataSet {
    List<Proyecto> findAll(Long empresaId);
    List<java.util.Map<String, Object>> autonomosConPendientes();

    Proyecto findById(Long empresaId, Long id);

    Long create(Long empresaId, ProyectoAgregarParameters p, String actor);

    void update(Long empresaId, Long id, ProyectoAgregarParameters p, String actor);

    void delete(Long empresaId, Long id, String actor);
}
