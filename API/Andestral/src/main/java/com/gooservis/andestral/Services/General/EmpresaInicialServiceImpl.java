package com.gooservis.andestral.Services.General;

import com.gooservis.andestral.DAO.Equipo.MiembroDataSet;
import com.gooservis.andestral.DAO.Equipo.ReglaDataSet;
import com.gooservis.andestral.DAO.Equipo.RolDataSet;
import com.gooservis.andestral.DAO.Motores.MotorDataSet;
import com.gooservis.andestral.Parameters.Equipo.MiembroAgregarParameters;
import com.gooservis.andestral.Parameters.Equipo.ReglaAgregarParameters;
import com.gooservis.andestral.Parameters.Equipo.RolAgregarParameters;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class EmpresaInicialServiceImpl implements EmpresaInicialService {
    private final RolDataSet roles;
    private final ReglaDataSet reglas;
    private final MiembroDataSet miembros;
    private final MotorDataSet motores;
    private final ObjectMapper json;
    private final boolean demo;

    public EmpresaInicialServiceImpl(RolDataSet roles, ReglaDataSet reglas, MiembroDataSet miembros, MotorDataSet motores, ObjectMapper json, @Value("${app.datos.demo:false}") boolean demo) {
        this.roles = roles;
        this.reglas = reglas;
        this.miembros = miembros;
        this.motores = motores;
        this.json = json;
        this.demo = demo;
    }

    @Override
    public void preparar(Long empresaId, String actor) {
        JsonNode inicial = leer();
        Map<String, Long> porNombre = new LinkedHashMap<>();
        for (JsonNode rol : inicial.get("roles")) {
            RolAgregarParameters p = new RolAgregarParameters();
            p.setNombre(rol.get("nombre").asString());
            p.setDescripcion(rol.get("descripcion").asString());
            Map<String, String> acciones = new LinkedHashMap<>();
            rol.get("acciones").properties().forEach(e -> acciones.put(e.getKey(), e.getValue().asString()));
            p.setAcciones(acciones);
            porNombre.put(p.getNombre(), roles.create(empresaId, p, actor));
        }
        for (JsonNode regla : inicial.get("reglas")) {
            ReglaAgregarParameters p = new ReglaAgregarParameters();
            p.setTitulo(regla.get("titulo").asString());
            p.setDetalle(regla.get("detalle").asString());
            p.setActiva(regla.get("activa").asBoolean());
            reglas.create(empresaId, p, actor);
        }
        motores.crearCatalogo(empresaId, List.of("claude", "openai"), actor);
        if (demo) sembrarEquipo(empresaId, actor, inicial, porNombre);
    }

    private void sembrarEquipo(Long empresaId, String actor, JsonNode inicial, Map<String, Long> porNombre) {
        for (JsonNode agente : inicial.get("demo").get("agentes")) {
            MiembroAgregarParameters p = new MiembroAgregarParameters();
            p.setNombre(agente.get(0).asString());
            p.setAgente(true);
            p.setRolId(porNombre.get(agente.get(1).asString()));
            p.setMotorCodigo(agente.get(2).asString());
            p.setModelo(agente.get(3).asString());
            p.setEspecialidad(agente.get(4).asString());
            p.setModo("claude".equals(p.getMotorCodigo()) ? "Edita y pregunta lo delicado" : "Escribe en el proyecto");
            p.setEsfuerzo("Medio");
            p.setInstrucciones("");
            p.setBusquedaWeb(false);
            p.setPalabra("Libre");
            p.setConectado(true);
            miembros.create(empresaId, p, actor);
        }
    }

    private JsonNode leer() {
        try (InputStream entrada = new ClassPathResource("defaults/inicial.json").getInputStream()) {
            return json.readTree(entrada);
        } catch (IOException error) {
            throw new IllegalStateException("No fue posible leer los datos iniciales", error);
        }
    }
}
