package com.gooservis.andestral.Models.Proyectos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Tarea extends BaseVersionado {
    private Long tareaId;
    private String tareaUuid;
    @JsonIgnore
    private Long empresaId;
    private Long proyectoId;
    private String titulo;
    private String descripcion;
    private String estadoTarea;
    private String prioridad;
    private Long creadaPorMiembroId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private List<Long> responsables;
    private List<Paso> pasos;
    private List<Nota> notas;
}
