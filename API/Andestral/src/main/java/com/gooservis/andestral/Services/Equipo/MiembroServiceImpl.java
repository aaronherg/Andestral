package com.gooservis.andestral.Services.Equipo;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Equipo.MiembroDataSet;
import com.gooservis.andestral.Models.Equipo.Miembro;
import com.gooservis.andestral.Parameters.Equipo.MiembroActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.MiembroAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MiembroServiceImpl implements MiembroService {
    private final MiembroDataSet datos;
    private final Predeterminados predeterminados;

    public MiembroServiceImpl(MiembroDataSet datos, Predeterminados predeterminados) {
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Miembro> listar(ContextoAutenticacion contexto) {
        return datos.findAll(contexto.empresaId());
    }

    @Override
    public Miembro obtener(ContextoAutenticacion contexto, Long id) {
        if (id == null) throw new IllegalArgumentException("miembroId es requerido");
        Miembro actual = datos.findById(contexto.empresaId(), id);
        if (actual == null) throw new IllegalArgumentException("El registro no existe o fue eliminado");
        return actual;
    }

    @Override
    @Transactional
    public Miembro crear(ContextoAutenticacion contexto, MiembroAgregarParameters parametro) {
        validar(contexto, parametro);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Miembro actualizar(ContextoAutenticacion contexto, MiembroActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        obtener(contexto, parametro.getMiembroId());
        validar(contexto, parametro);
        datos.update(contexto.empresaId(), parametro.getMiembroId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getMiembroId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void validar(ContextoAutenticacion contexto, MiembroAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getNombre() == null || parametro.getNombre().isBlank()) throw new IllegalArgumentException("nombre es requerido");
        if (parametro.getRolId() == null) throw new IllegalArgumentException("rolId es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
