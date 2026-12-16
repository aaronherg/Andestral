package com.gooservis.andestral.Services.Proyectos;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Proyectos.TareaDataSet;
import com.gooservis.andestral.Models.Proyectos.Tarea;
import com.gooservis.andestral.Parameters.Proyectos.TareaActualizarParameters;
import com.gooservis.andestral.Parameters.Proyectos.TareaAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TareaServiceImpl implements TareaService {
    private final TareaDataSet datos;
    private final Predeterminados predeterminados;

    public TareaServiceImpl(TareaDataSet datos, Predeterminados predeterminados) {
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Tarea> listar(ContextoAutenticacion contexto) {
        return datos.findAll(contexto.empresaId());
    }

    @Override
    public Tarea obtener(ContextoAutenticacion contexto, Long id) {
        if (id == null) throw new IllegalArgumentException("tareaId es requerido");
        Tarea actual = datos.findById(contexto.empresaId(), id);
        if (actual == null) throw new IllegalArgumentException("El registro no existe o fue eliminado");
        return actual;
    }

    @Override
    @Transactional
    public Tarea crear(ContextoAutenticacion contexto, TareaAgregarParameters parametro) {
        validar(contexto, parametro);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Tarea actualizar(ContextoAutenticacion contexto, TareaActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        obtener(contexto, parametro.getTareaId());
        validar(contexto, parametro);
        datos.update(contexto.empresaId(), parametro.getTareaId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getTareaId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void validar(ContextoAutenticacion contexto, TareaAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getProyectoId() == null) throw new IllegalArgumentException("proyectoId es requerido");
        if (parametro.getTitulo() == null || parametro.getTitulo().isBlank()) throw new IllegalArgumentException("titulo es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
