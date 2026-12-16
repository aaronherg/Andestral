package com.gooservis.andestral.Parameters.Proyectos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SeguimientoParameters {
    private Long tareaId;
    private Long proyectoId;
    private Long pasoId;
    private Long entregaId;
    private Long miembroId;
    private String estadoTarea;
    private Boolean hecho;
    private Boolean integrar;
    private String texto;
    private String motivo;
}
