package com.gooservis.andestral.Services.Proyectos;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Proyectos.ProyectoDataSet;
import com.gooservis.andestral.Models.Proyectos.Proyecto;
import com.gooservis.andestral.Parameters.Proyectos.ProyectoActualizarParameters;
import com.gooservis.andestral.Parameters.Proyectos.ProyectoAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProyectoServiceImpl implements ProyectoService {
    private final ProyectoDataSet datos;
    private final Predeterminados predeterminados;

    public ProyectoServiceImpl(ProyectoDataSet datos, Predeterminados predeterminados) {
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Proyecto> listar(ContextoAutenticacion contexto) {
        return datos.findAll(contexto.empresaId());
    }

    @Override
    public Proyecto obtener(ContextoAutenticacion contexto, Long id) {
        if (id == null) throw new IllegalArgumentException("proyectoId es requerido");
        Proyecto actual = datos.findById(contexto.empresaId(), id);
        if (actual == null) throw new IllegalArgumentException("El registro no existe o fue eliminado");
        return actual;
    }

    @Override
    @Transactional
    public Proyecto crear(ContextoAutenticacion contexto, ProyectoAgregarParameters parametro) {
        validar(contexto, parametro);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Proyecto actualizar(ContextoAutenticacion contexto, ProyectoActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        obtener(contexto, parametro.getProyectoId());
        validar(contexto, parametro);
        datos.update(contexto.empresaId(), parametro.getProyectoId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getProyectoId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void validar(ContextoAutenticacion contexto, ProyectoAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getNombre() == null || parametro.getNombre().isBlank()) throw new IllegalArgumentException("nombre es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
