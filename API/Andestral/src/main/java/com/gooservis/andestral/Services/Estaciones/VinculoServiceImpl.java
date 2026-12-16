package com.gooservis.andestral.Services.Estaciones;

import com.gooservis.andestral.Componentes.Eventos;
import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.DAO.Estaciones.VinculoDataSet;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VinculoServiceImpl implements VinculoService {
    private final VinculoDataSet datos;
    private final Predeterminados predeterminados;
    private final Eventos eventos;
    private final SecureRandom azar = new SecureRandom();

    public VinculoServiceImpl(VinculoDataSet datos, Predeterminados predeterminados, Eventos eventos) {
        this.datos = datos;
        this.predeterminados = predeterminados;
        this.eventos = eventos;
    }

    @Override
    public Map<String, Object> generarCodigo(ContextoAutenticacion contexto) {
        String codigo = String.format("%04d-%04d", azar.nextInt(10_000), azar.nextInt(10_000));
        datos.crearCodigo(contexto.empresaId(), Texto.huella(codigo), Timestamp.from(Instant.now().plusSeconds(900)));
        return Map.of("codigo", codigo);
    }

    @Override
    @Transactional
    public Map<String, Object> vincular(String codigo, String nombre, String sistema, List<String> motores) {
        String hash = Texto.huella(Texto.limpio(codigo));
        Long empresaId = datos.empresaPorCodigo(hash);
        if (empresaId == null) throw new IllegalArgumentException("El código de vínculo no es válido o venció.");
        String equipo = Texto.limpio(nombre).isEmpty() ? "Equipo" : Texto.limpio(nombre);
        byte[] bytes = new byte[32];
        azar.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Long id = datos.crearEstacion(empresaId, equipo, Texto.limpio(sistema), Texto.unir(motores == null ? List.of() : motores), Texto.huella(token));
        datos.consumir(hash);
        eventos.cambio(empresaId, "estaciones");
        return Map.of("token", token, "estacionId", id);
    }

    @Override
    @Transactional
    public void asignar(ContextoAutenticacion contexto, Long estacionId, List<Long> proyectos) {
        predeterminados.exigir("estacion", estacionId, contexto.empresaId());
        List<Long> lista = proyectos == null ? List.of() : proyectos;
        lista.forEach(id -> predeterminados.exigir("proyecto", id, contexto.empresaId()));
        datos.asignarProyectos(contexto.empresaId(), estacionId, lista);
        eventos.cambio(contexto.empresaId(), "proyectos");
    }
}
