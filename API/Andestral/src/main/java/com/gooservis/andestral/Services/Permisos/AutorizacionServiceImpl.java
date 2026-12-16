package com.gooservis.andestral.Services.Permisos;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Permisos.AutorizacionDataSet;
import com.gooservis.andestral.Models.Permisos.Autorizacion;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionActualizarParameters;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutorizacionServiceImpl implements AutorizacionService {
    private final AutorizacionDataSet datos;
    private final Predeterminados predeterminados;

    public AutorizacionServiceImpl(AutorizacionDataSet datos, Predeterminados predeterminados) {
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Autorizacion> listar(ContextoAutenticacion contexto) {
        return datos.findAll(contexto.empresaId());
    }

    @Override
    public Autorizacion obtener(ContextoAutenticacion contexto, Long id) {
        if (id == null) throw new IllegalArgumentException("autorizacionId es requerido");
        Autorizacion actual = datos.findById(contexto.empresaId(), id);
        if (actual == null) throw new IllegalArgumentException("El registro no existe o fue eliminado");
        return actual;
    }

    @Override
    @Transactional
    public Autorizacion crear(ContextoAutenticacion contexto, AutorizacionAgregarParameters parametro) {
        validar(contexto, parametro);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Autorizacion actualizar(ContextoAutenticacion contexto, AutorizacionActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        obtener(contexto, parametro.getAutorizacionId());
        validar(contexto, parametro);
        datos.update(contexto.empresaId(), parametro.getAutorizacionId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getAutorizacionId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void validar(ContextoAutenticacion contexto, AutorizacionAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getMiembroId() == null) throw new IllegalArgumentException("miembroId es requerido");
        if (parametro.getTitulo() == null || parametro.getTitulo().isBlank()) throw new IllegalArgumentException("titulo es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
