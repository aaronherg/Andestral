package com.gooservis.andestral.Services.Motores;

import com.gooservis.andestral.Componentes.Predeterminados;
import com.gooservis.andestral.DAO.Motores.MotorDataSet;
import com.gooservis.andestral.Models.Motores.Motor;
import com.gooservis.andestral.Parameters.Motores.MotorParameters;
import com.gooservis.andestral.Security.Cifrador;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import com.gooservis.andestral.Services.IA.ProveedorIA;
import com.gooservis.andestral.Services.Conector.OrdenesService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class MotorServiceImpl implements MotorService {
    private final MotorDataSet datos;
    private final Predeterminados predeterminados;
    private final ObjectProvider<Cifrador> cifrador;
    private final JsonNode catalogo;
    private final ProveedorIA ia;
    private final OrdenesService ordenes;

    public MotorServiceImpl(MotorDataSet datos, Predeterminados predeterminados, ObjectProvider<Cifrador> cifrador, ObjectMapper json, ProveedorIA ia, OrdenesService ordenes) {
        this.ordenes = ordenes;
        this.ia = ia;
        this.datos = datos;
        this.predeterminados = predeterminados;
        this.cifrador = cifrador;
        try (InputStream entrada = new ClassPathResource("defaults/motores.json").getInputStream()) {
            this.catalogo = json.readTree(entrada);
        } catch (IOException error) {
            throw new IllegalStateException("No fue posible leer el catálogo de motores", error);
        }
    }

    @Override
    public List<Motor> listar(ContextoAutenticacion contexto) {
        List<Motor> lista = datos.findAll(contexto.empresaId());
        lista.forEach(this::completar);
        return lista;
    }

    @Override
    public Motor guardar(ContextoAutenticacion contexto, MotorParameters p) {
        if (p == null || p.getCodigo() == null || !catalogo.has(p.getCodigo())) throw new IllegalArgumentException("El motor no es válido.");
        Motor actual = datos.findByCodigo(contexto.empresaId(), p.getCodigo());
        if (actual == null) throw new IllegalArgumentException("El motor no existe.");
        boolean porPlan = "Plan".equals(p.getAcceso());
        p.setAcceso(porPlan ? "Plan" : "API");
        if (p.getHabilitados() == null || p.getHabilitados().isEmpty()) throw new IllegalArgumentException("Habilita al menos un modelo.");
        List<String> disponibles;
        String cifrada = null;
        String pista = null;
        if (porPlan) {
            predeterminados.exigir("estacion", p.getEstacionId(), contexto.empresaId());
            disponibles = delPlan(contexto.empresaId(), p.getEstacionId(), p.getCodigo());
            p.setHabilitados(elegir(p.getHabilitados(), disponibles));
        } else {
            p.setEstacionId(null);
            String clave = p.getClave() == null ? "" : p.getClave().trim();
            if (clave.isEmpty() && actual.getClaveCifrada() == null) throw new IllegalArgumentException("Escribe la API key.");
            disponibles = conNombres(p.getCodigo(), ia.modelos(p.getCodigo(), clave.isEmpty() ? clave(contexto.empresaId(), p.getCodigo()) : clave));
            p.setHabilitados(elegir(p.getHabilitados(), disponibles));
            if (!clave.isEmpty()) {
                cifrada = cifrar(clave);
                pista = clave.substring(Math.max(0, clave.length() - 4));
            }
        }
        datos.guardar(contexto.empresaId(), p, cifrada, pista, contexto.usuarioUuid());
        datos.guardarModelos(contexto.empresaId(), p.getCodigo(), disponibles);
        Motor guardado = datos.findByCodigo(contexto.empresaId(), p.getCodigo());
        completar(guardado);
        return guardado;
    }

    @Override
    public void desconectar(ContextoAutenticacion contexto, String codigo) {
        datos.desconectar(contexto.empresaId(), codigo, contexto.usuarioUuid());
    }

    @Override
    public String clave(Long empresaId, String codigo) {
        Motor motor = datos.findByCodigo(empresaId, codigo);
        if (motor == null || motor.getClaveCifrada() == null) return null;
        try {
            return requerido().descifrar(motor.getClaveCifrada());
        } catch (Exception error) {
            throw new IllegalStateException("No fue posible leer la clave del motor", error);
        }
    }

    @Override
    public String identificadorModelo(String codigo, String modelo) {
        JsonNode valor = catalogo.path(codigo).path("identificadores").path(modelo);
        return valor.isMissingNode() ? modelo : valor.asString();
    }

    private List<String> elegir(List<String> pedidos, List<String> disponibles) {
        List<String> elegidos = pedidos.stream().filter(disponibles::contains).toList();
        if (elegidos.isEmpty()) elegidos = disponibles.stream().filter(m -> m.contains("codex")).limit(1).toList();
        return elegidos.isEmpty() ? disponibles.stream().limit(1).toList() : elegidos;
    }

    private List<String> delPlan(Long empresaId, Long estacionId, String codigo) {
        var respuesta = ordenes.ejecutar(empresaId, estacionId, "planes", java.util.Map.of("motor", codigo), 40);
        if (!Boolean.TRUE.equals(respuesta.get("listo"))) {
            throw new IllegalArgumentException(String.valueOf(respuesta.getOrDefault("detalle", "Ese equipo no tiene la sesión iniciada.")));
        }
        List<String> modelos = new ArrayList<>();
        if (respuesta.get("modelos") instanceof List<?> lista) lista.forEach(m -> modelos.add(String.valueOf(m)));
        if (modelos.isEmpty()) catalogo.path(codigo).path("modelos").forEach(m -> modelos.add(m.asString()));
        return "claude".equals(codigo) ? textos(catalogo.path(codigo).path("modelos")) : modelos;
    }

    private List<String> conNombres(String codigo, List<String> identificadores) {
        java.util.Map<String, String> nombres = new java.util.HashMap<>();
        catalogo.path(codigo).path("identificadores").properties().forEach(e -> nombres.putIfAbsent(e.getValue().asString(), e.getKey()));
        return identificadores.stream().map(id -> "claude".equals(codigo) ? nombres.getOrDefault(id, id) : id).toList();
    }

    private String cifrar(String clave) {
        try {
            return requerido().cifrar(clave);
        } catch (Exception error) {
            throw new IllegalStateException("No fue posible cifrar la clave", error);
        }
    }

    private Cifrador requerido() {
        Cifrador valor = cifrador.getIfAvailable();
        if (valor == null) throw new IllegalStateException("El cifrado no está activo en el servidor");
        return valor;
    }

    private void completar(Motor motor) {
        JsonNode info = catalogo.path(motor.getCodigo());
        motor.setNombre(info.path("nombre").asString());
        motor.setEmpresa(info.path("empresa").asString());
        motor.setPrograma(info.path("programa").asString());
        motor.setModelos(motor.getModelosDisponibles() == null || motor.getModelosDisponibles().isEmpty() ? textos(info.path("modelos")) : motor.getModelosDisponibles());
        motor.setEsfuerzos(textos(info.path("esfuerzos")));
        List<List<String>> modos = new ArrayList<>();
        info.path("modos").forEach(m -> modos.add(textos(m)));
        motor.setModos(modos);
    }

    private List<String> textos(JsonNode nodo) {
        List<String> lista = new ArrayList<>();
        nodo.forEach(v -> lista.add(v.asString()));
        return lista;
    }
}
