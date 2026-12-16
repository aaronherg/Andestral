package com.gooservis.andestral.Services.Equipo;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.Componentes.Voces;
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
    private final Voces voces;

    public MiembroServiceImpl(MiembroDataSet datos, Predeterminados predeterminados, Voces voces) {
        this.voces = voces;
        this.datos = datos;
        this.predeterminados = predeterminados;
    }

    @Override
    public List<Miembro> listar(ContextoAutenticacion contexto) {
        List<Miembro> lista = datos.findAll(contexto.empresaId());
        java.util.Set<String> usadas = new java.util.HashSet<>(lista.stream().map(Miembro::getVoz).filter(java.util.Objects::nonNull).toList());
        lista.stream().filter(m -> Boolean.TRUE.equals(m.getAgente()) && Texto.limpio(m.getVoz()).isEmpty()).forEach(m -> {
            m.setVoz(voces.libre(usadas));
            usadas.add(m.getVoz());
            datos.guardarVoz(contexto.empresaId(), m.getMiembroId(), m.getVoz());
        });
        return lista;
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
        darVoz(contexto, parametro, null);
        return obtener(contexto, datos.create(contexto.empresaId(), parametro, contexto.usuarioUuid()));
    }

    @Override
    @Transactional
    public Miembro actualizar(ContextoAutenticacion contexto, MiembroActualizarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        Miembro anterior = obtener(contexto, parametro.getMiembroId());
        validar(contexto, parametro);
        darVoz(contexto, parametro, anterior);
        datos.update(contexto.empresaId(), parametro.getMiembroId(), parametro, contexto.usuarioUuid());
        return obtener(contexto, parametro.getMiembroId());
    }

    @Override
    @Transactional
    public void eliminar(ContextoAutenticacion contexto, Long id) {
        obtener(contexto, id);
        datos.delete(contexto.empresaId(), id, contexto.usuarioUuid());
    }

    private void darVoz(ContextoAutenticacion contexto, MiembroAgregarParameters parametro, Miembro anterior) {
        if (!Boolean.TRUE.equals(parametro.getAgente())) {
            parametro.setVoz(null);
            return;
        }
        List<Miembro> otros = datos.findAll(contexto.empresaId()).stream()
                .filter(m -> anterior == null || !m.getMiembroId().equals(anterior.getMiembroId())).toList();
        List<String> usadas = otros.stream().map(Miembro::getVoz).filter(java.util.Objects::nonNull).toList();
        String pedida = Texto.limpio(parametro.getVoz());
        if (pedida.isEmpty() && anterior != null) pedida = Texto.limpio(anterior.getVoz());
        if (pedida.isEmpty()) {
            parametro.setVoz(voces.libre(usadas));
            return;
        }
        if (!voces.existe(pedida)) throw new IllegalArgumentException("Esa voz no existe.");
        String elegida = pedida;
        otros.stream().filter(m -> elegida.equals(m.getVoz())).findFirst().ifPresent(m -> {
            throw new IllegalArgumentException("Esa voz ya la usa " + m.getNombre() + ".");
        });
        parametro.setVoz(elegida);
    }

    private void validar(ContextoAutenticacion contexto, MiembroAgregarParameters parametro) {
        if (parametro == null) throw new IllegalArgumentException("Los datos son requeridos");
        if (parametro.getNombre() == null || parametro.getNombre().isBlank()) throw new IllegalArgumentException("nombre es requerido");
        if (parametro.getRolId() == null) throw new IllegalArgumentException("rolId es requerido");
        predeterminados.completar(contexto.empresaId(), parametro);
    }
}
