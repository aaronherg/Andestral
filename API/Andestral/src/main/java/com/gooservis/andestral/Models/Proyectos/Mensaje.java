package com.gooservis.andestral.Models.Proyectos;

import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Mensaje extends BaseVersionado {
    private Long mensajeId;
    private Long proyectoId;
    private Long miembroId;
    private String texto;
    private String tareas;
}
