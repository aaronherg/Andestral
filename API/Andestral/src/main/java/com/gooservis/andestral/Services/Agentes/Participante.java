package com.gooservis.andestral.Services.Agentes;

import com.gooservis.andestral.Models.Equipo.Miembro;
import com.gooservis.andestral.Models.Equipo.Rol;
import com.gooservis.andestral.Models.Motores.Motor;

record Participante(Miembro miembro, Rol rol, Motor motor, String clave, String modelo) {

    String nivel(String accion) {
        return rol == null || rol.getAcciones() == null ? "No" : rol.getAcciones().getOrDefault(accion, "No");
    }

    boolean soloLee() {
        String modo = miembro.getModo() == null ? "" : miembro.getModo();
        return modo.startsWith("Solo");
    }

    boolean preguntaTodo() {
        return "Pregunta antes de cambiar".equals(miembro.getModo());
    }

    String esfuerzo() {
        return switch (miembro.getEsfuerzo() == null ? "" : miembro.getEsfuerzo()) {
            case "Bajo" -> "low";
            case "Alto" -> "high";
            case "Muy alto" -> "xhigh";
            case "Máximo" -> "max";
            default -> "medium";
        };
    }
}
