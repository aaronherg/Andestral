package com.gooservis.andestral.Parameters.Proyectos;

import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TareaAgregarParameters {
    private Long proyectoId;
    private String titulo;
    private String descripcion;
    private String estadoTarea;
    private String prioridad;
    private Long creadaPorMiembroId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private List<Long> responsables;
}
