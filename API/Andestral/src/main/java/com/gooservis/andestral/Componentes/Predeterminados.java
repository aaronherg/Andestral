package com.gooservis.andestral.Componentes;

import com.gooservis.andestral.DAO.General.ValidacionDataSet;
import com.gooservis.andestral.Parameters.Equipo.MiembroAgregarParameters;
import com.gooservis.andestral.Parameters.Equipo.ReglaAgregarParameters;
import com.gooservis.andestral.Parameters.Equipo.RolAgregarParameters;
import com.gooservis.andestral.Parameters.Estaciones.EstacionAgregarParameters;
import com.gooservis.andestral.Parameters.Permisos.AutorizacionAgregarParameters;
import com.gooservis.andestral.Parameters.Proyectos.ProyectoAgregarParameters;
import com.gooservis.andestral.Parameters.Proyectos.TareaAgregarParameters;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class Predeterminados {
    private static final Set<String> PALABRAS = Set.of("Libre", "ConPermiso", "Silencio");
    private static final Set<String> ESTADOS = Set.of("PorHacer", "EnCurso", "EnRevision", "Hecha");
    private static final Set<String> PRIORIDADES = Set.of("Alta", "Media", "Baja");
    private static final Set<String> NIVELES = Set.of("No", "Permiso", "Libre");
    private final ValidacionDataSet validacion;

    public Predeterminados(ValidacionDataSet validacion) {
        this.validacion = validacion;
    }

    public void completar(Long empresaId, Object parametro) {
        if (parametro instanceof MiembroAgregarParameters p) {
            exigir("rol", p.getRolId(), empresaId);
            if (p.getAgente() == null) p.setAgente(true);
            if (p.getBusquedaWeb() == null) p.setBusquedaWeb(false);
            if (p.getConectado() == null) p.setConectado(true);
            if (p.getPalabra() == null || !PALABRAS.contains(p.getPalabra())) p.setPalabra("Libre");
        } else if (parametro instanceof RolAgregarParameters p) {
            if (p.getAcciones() != null && p.getAcciones().values().stream().anyMatch(v -> !NIVELES.contains(v))) {
                throw new IllegalArgumentException("Hay un nivel de permiso que no es válido.");
            }
        } else if (parametro instanceof ReglaAgregarParameters p) {
            if (p.getActiva() == null) p.setActiva(true);
        } else if (parametro instanceof EstacionAgregarParameters p) {
            if (p.getMotores() == null) p.setMotores(List.of());
        } else if (parametro instanceof ProyectoAgregarParameters p) {
            if (p.getEstacionId() != null) exigir("estacion", p.getEstacionId(), empresaId);
            if (p.getRevisionObligatoria() == null) p.setRevisionObligatoria(false);
            if (p.getFechaInicio() == null) p.setFechaInicio(LocalDate.now());
            if (p.getAutonomo() == null) p.setAutonomo(true);
            exigirTodos(p.getIntegrantes(), empresaId);
        } else if (parametro instanceof TareaAgregarParameters p) {
            exigir("proyecto", p.getProyectoId(), empresaId);
            if (p.getEstadoTarea() == null || !ESTADOS.contains(p.getEstadoTarea())) p.setEstadoTarea("PorHacer");
            if (p.getPrioridad() == null || !PRIORIDADES.contains(p.getPrioridad())) p.setPrioridad("Media");
            if (p.getCreadaPorMiembroId() != null) exigir("miembro", p.getCreadaPorMiembroId(), empresaId);
            exigirTodos(p.getResponsables(), empresaId);
        } else if (parametro instanceof AutorizacionAgregarParameters p) {
            exigir("miembro", p.getMiembroId(), empresaId);
            if (p.getUrgente() == null) p.setUrgente(false);
            if (p.getCadena() == null) p.setCadena(List.of());
        }
    }

    public void exigir(String entidad, Long id, Long empresaId) {
        if (id == null || !validacion.existe(entidad, id, empresaId)) throw new IllegalArgumentException("El " + entidad + " indicado no existe.");
    }

    public void exigirTodos(List<Long> miembros, Long empresaId) {
        if (miembros == null) return;
        miembros.forEach(id -> exigir("miembro", id, empresaId));
    }
}
