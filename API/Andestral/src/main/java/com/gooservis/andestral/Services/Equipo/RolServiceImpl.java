package com.gooservis.andestral.Services.Equipo;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Equipo.RolDataSet;
import com.gooservis.andestral.Models.Equipo.Rol;
import com.gooservis.andestral.Parameters.Equipo.RolActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.RolAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RolServiceImpl implements RolService {
    private final RolDataSet datos;
    private final Predeterminados predeterminados;

    public RolServiceImpl(RolDataSet datos, Predeterminados predeterminados) {
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Rol> listar(ContextoAutenticacion contexto) {
        return datos.findAll(contexto.empresaId());
    }

    @Override
    public Rol obtener(ContextoAutenticacion contexto, Long id) {
        if (id == null) throw new IllegalArgumentException("rolId es requerido");
        Rol actual = datos.findById(contexto.empresaId(), id);
        if (actual == null) throw new IllegalArgumentException("El registro no existe o fue eliminado");
        return actual;
    }

    @Override
    @Transactional
    public Rol crear(ContextoAutenticacion contexto, RolAgregarParameters parametro) {
        validar(contexto, parametro);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Rol actualizar(ContextoAutenticacion contexto, RolActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        obtener(contexto, parametro.getRolId());
        validar(contexto, parametro);
        datos.update(contexto.empresaId(), parametro.getRolId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getRolId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void validar(ContextoAutenticacion contexto, RolAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getNombre() == null || parametro.getNombre().isBlank()) throw new IllegalArgumentException("nombre es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
