package com.gooservis.andestral.Services;

import com.gooservis.andestral.DAO.Default.DefaultDataSet;
import com.gooservis.andestral.Models.Default;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Add;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Update;
import com.gooservis.andestral.Parameters.Response.PaginationResponse;
import org.springframework.stereotype.Service;

@Service
public class DefaultService {
    private final DefaultDataSet datos;

    public DefaultService(DefaultDataSet datos) {
        this.datos = datos;
    }

    public Object crear(Add parametro, String actor) {
        if (parametro == null || parametro.getNombre() == null || parametro.getNombre().isBlank()) {
            throw new IllegalArgumentException("nombre es requerido");
        }
        return datos.create(parametro, actor);
    }

    public Object actualizar(Update parametro, String actor) {
        if (parametro == null || parametro.getDefaultUuid() == null
                || parametro.getDefaultUuid().isBlank()) {
            throw new IllegalArgumentException("defaultUuid es requerido");
        }
        return datos.update(parametro, actor);
    }

    public Object id(Long id) {
        return datos.findById(id);
    }

    public Object all() {
        return datos.findAll();
    }

    public PaginationResponse<Default> pages(
            Integer page,
            Integer size
    ) {
        return datos.findAllPages(page, size);
    }

    public boolean eliminar(Long id, String actor) {
        return datos.delete(id, actor);
    }
}
