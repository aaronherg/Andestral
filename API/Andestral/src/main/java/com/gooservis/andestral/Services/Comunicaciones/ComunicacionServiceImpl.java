package com.gooservis.andestral.Services.Comunicaciones;

import com.gooservis.andestral.Componentes.Eventos;
import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.DAO.Comunicaciones.ComunicacionDataSet;
import com.gooservis.andestral.DAO.Permisos.RegistroDataSet;
import com.gooservis.andestral.Models.Comunicaciones.Llamada;
import com.gooservis.andestral.Models.Comunicaciones.Reunion;
import com.gooservis.andestral.Parameters.Comunicaciones.ReunionParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComunicacionServiceImpl implements ComunicacionService {
    private final ComunicacionDataSet datos;
    private final RegistroDataSet registros;
    private final Predeterminados predeterminados;
    private final Eventos eventos;

    public ComunicacionServiceImpl(ComunicacionDataSet datos, RegistroDataSet registros, Predeterminados predeterminados, Eventos eventos) {
        this.datos = datos;
        this.registros = registros;
        this.predeterminados = predeterminados;
        this.eventos = eventos;
    }

    @Override
    public List<Reunion> reuniones(ContextoAutenticacion contexto) {
        return datos.reuniones(contexto.empresaId());
    }

    @Override
    @Transactional
    public Reunion agendar(ContextoAutenticacion contexto, ReunionParameters p) {
        if (p == null || Texto.limpio(p.getTitulo()).isEmpty() || p.getFecha() == null || !Texto.limpio(p.getHora()).matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            throw new IllegalArgumentException("Completa el tema, el día y la hora.");
        }
        if (p.getParticipantes() == null || p.getParticipantes().isEmpty()) throw new IllegalArgumentException("Elige al menos un participante.");
        predeterminados.exigirTodos(p.getParticipantes(), contexto.empresaId());
        Reunion r = new Reunion();
        r.setTitulo(p.getTitulo().trim());
        r.setFecha(p.getFecha());
        r.setHora(p.getHora().trim());
        String temas = Texto.unir(p.getTemas());
        r.setTemas(temas == null || temas.isBlank() ? r.getTitulo() : temas);
        r.setParticipantes(p.getParticipantes());
        Long id = datos.crearReunion(contexto.empresaId(), r, contexto.usuarioUuid());
        registros.anotar(contexto.empresaId(), contexto.nombre(), "agendó \"" + r.getTitulo() + "\"", contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "comunicaciones");
        return datos.reunion(contexto.empresaId(), id);
    }

    @Override
    @Transactional
    public Reunion cerrar(ContextoAutenticacion contexto, ReunionParameters p) {
        Reunion r = exigir(contexto, p);
        datos.cerrarReunion(contexto.empresaId(), r.getReunionId(), contexto.usuarioUuid());
        registros.anotar(contexto.empresaId(), contexto.nombre(), "cerró la reunión \"" + r.getTitulo() + "\"", contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "comunicaciones");
        return datos.reunion(contexto.empresaId(), r.getReunionId());
    }

    @Override
    @Transactional
    public Reunion acordar(ContextoAutenticacion contexto, ReunionParameters p) {
        Reunion r = exigir(contexto, p);
        if (Texto.limpio(p.getTexto()).isEmpty()) throw new IllegalArgumentException("Escribe el acuerdo.");
        if (p.getMiembroId() != null) predeterminados.exigir("miembro", p.getMiembroId(), contexto.empresaId());
        datos.agregarAcuerdo(contexto.empresaId(), r.getReunionId(), p.getMiembroId(), p.getTexto().trim(), contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "comunicaciones");
        return datos.reunion(contexto.empresaId(), r.getReunionId());
    }

    @Override
    public List<Llamada> llamadas(ContextoAutenticacion contexto) {
        return datos.llamadas(contexto.empresaId());
    }

    @Override
    @Transactional
    public void registrarLlamada(ContextoAutenticacion contexto, com.gooservis.andestral.Parameters.Comunicaciones.LlamadaParameters p) {
        if (p == null || p.getMiembroId() == null) throw new IllegalArgumentException("Falta el participante de la llamada.");
        predeterminados.exigir("miembro", p.getMiembroId(), contexto.empresaId());
        Llamada llamada = new Llamada();
        llamada.setMiembroId(p.getMiembroId());
        llamada.setMotivo(Texto.limpio(p.getMotivo()).isEmpty() ? "Llamada" : Texto.limpio(p.getMotivo()));
        llamada.setTipo(Set.of("Entrante", "Saliente", "Perdida").contains(Texto.limpio(p.getTipo())) ? p.getTipo() : "Saliente");
        llamada.setSegundos(0);
        Long id = datos.crearLlamada(contexto.empresaId(), llamada, contexto.usuarioUuid());
        int segundos = p.getSegundos() == null ? 0 : Math.max(0, p.getSegundos());
        datos.cerrarLlamada(contexto.empresaId(), id, segundos, Texto.limpio(p.getResumen()), llamada.getTipo(), contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "comunicaciones");
    }

    private Reunion exigir(ContextoAutenticacion contexto, ReunionParameters p) {
        Reunion r = p == null || p.getReunionId() == null ? null : datos.reunion(contexto.empresaId(), p.getReunionId());
        if (r == null) throw new IllegalArgumentException("La reunión no existe.");
        return r;
    }
}
