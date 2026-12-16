package com.gooservis.andestral.Services.Equipo;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Equipo.ReglaDataSet;
import com.gooservis.andestral.Models.Equipo.Regla;
import com.gooservis.andestral.Parameters.Equipo.ReglaActualizarParameters;
import com.gooservis.andestral.Parameters.Equipo.ReglaAgregarParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReglaServiceImpl implements ReglaService {
    private final ReglaDataSet datos;
    private final Predeterminados predeterminados;

    public ReglaServiceImpl(ReglaDataSet datos, Predeterminados predeterminados) {
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Regla> listar(ContextoAutenticacion contexto) {
        return datos.findAll(contexto.empresaId());
    }

    @Override
    public Regla obtener(ContextoAutenticacion contexto, Long id) {
        if (id == null) throw new IllegalArgumentException("reglaId es requerido");
        Regla actual = datos.findById(contexto.empresaId(), id);
        if (actual == null) throw new IllegalArgumentException("El registro no existe o fue eliminado");
        return actual;
    }

    @Override
    @Transactional
    public Regla crear(ContextoAutenticacion contexto, ReglaAgregarParameters parametro) {
        validar(contexto, parametro);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Regla actualizar(ContextoAutenticacion contexto, ReglaActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        obtener(contexto, parametro.getReglaId());
        validar(contexto, parametro);
        datos.update(contexto.empresaId(), parametro.getReglaId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getReglaId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void validar(ContextoAutenticacion contexto, ReglaAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getTitulo() == null || parametro.getTitulo().isBlank()) throw new IllegalArgumentException("titulo es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
