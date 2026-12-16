package com.gooservis.andestral.Services.Estaciones;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Estaciones.EstacionDataSet;
import com.gooservis.andestral.Models.Estaciones.Estacion;
import com.gooservis.andestral.Parameters.Estaciones.EstacionActualizarParameters;
import com.gooservis.andestral.Parameters.Estaciones.EstacionAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstacionServiceImpl implements EstacionService {
    private final EstacionDataSet datos;
    private final Predeterminados predeterminados;

    public EstacionServiceImpl(EstacionDataSet datos, Predeterminados predeterminados) {
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Estacion> listar(ContextoAutenticacion contexto) {
        return datos.findAll(contexto.empresaId());
    }

    @Override
    public Estacion obtener(ContextoAutenticacion contexto, Long id) {
        if (id == null) throw new IllegalArgumentException("estacionId es requerido");
        Estacion actual = datos.findById(contexto.empresaId(), id);
        if (actual == null) throw new IllegalArgumentException("El registro no existe o fue eliminado");
        return actual;
    }

    @Override
    @Transactional
    public Estacion crear(ContextoAutenticacion contexto, EstacionAgregarParameters parametro) {
        validar(contexto, parametro);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Estacion actualizar(ContextoAutenticacion contexto, EstacionActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        obtener(contexto, parametro.getEstacionId());
        validar(contexto, parametro);
        datos.update(contexto.empresaId(), parametro.getEstacionId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getEstacionId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void validar(ContextoAutenticacion contexto, EstacionAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getNombre() == null || parametro.getNombre().isBlank()) throw new IllegalArgumentException("nombre es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
