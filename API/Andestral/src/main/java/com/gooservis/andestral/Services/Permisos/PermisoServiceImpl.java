package com.gooservis.andestral.Services.Permisos;

import com.gooservis.andestral.Componentes.Eventos;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.DAO.Permisos.AutorizacionDataSet;
import com.gooservis.andestral.DAO.Permisos.RegistroDataSet;
import com.gooservis.andestral.Models.Permisos.Autorizacion;
import com.gooservis.andestral.Models.Permisos.Registro;
import com.gooservis.andestral.Parameters.Permisos.RespuestaParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PermisoServiceImpl implements PermisoService {
    private final AutorizacionDataSet autorizaciones;
    private final RegistroDataSet registros;
    private final Eventos eventos;

    public PermisoServiceImpl(AutorizacionDataSet autorizaciones, RegistroDataSet registros, Eventos eventos) {
        this.autorizaciones = autorizaciones;
        this.registros = registros;
        this.eventos = eventos;
    }

    @Override
    @Transactional
    public Autorizacion responder(ContextoAutenticacion contexto, RespuestaParameters p) {
        if (p == null || p.getAutorizacionId() == null || p.getAprobar() == null) throw new IllegalArgumentException("Faltan datos de la respuesta.");
        Autorizacion pedido = autorizaciones.findById(contexto.empresaId(), p.getAutorizacionId());
        if (pedido == null) throw new IllegalArgumentException("El pedido no existe.");
        if (!"Pendiente".equals(pedido.getEstadoAutorizacion())) throw new IllegalArgumentException("Ese pedido ya fue respondido.");
        String nota = Texto.limpio(p.getNota());
        if (!p.getAprobar() && nota.isEmpty()) throw new IllegalArgumentException("Explica por qué lo niegas.");
        registros.responder(contexto.empresaId(), p.getAutorizacionId(), p.getAprobar() ? "Aprobada" : "Negada", nota, contexto.usuarioUuid());
        registros.anotar(contexto.empresaId(), contexto.nombre(), (p.getAprobar() ? "aprobó" : "negó") + " \"" + pedido.getTitulo() + "\"" + (nota.isEmpty() ? "" : " — " + nota), contexto.usuarioUuid());
        eventos.cambio(contexto.empresaId(), "permisos");
        return autorizaciones.findById(contexto.empresaId(), p.getAutorizacionId());
    }

    @Override
    public List<Registro> registros(ContextoAutenticacion contexto) {
        return registros.findAll(contexto.empresaId());
    }
}
