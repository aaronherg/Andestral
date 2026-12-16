package com.gooservis.andestral.Parameters.Proyectos;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProyectoActualizarParameters extends ProyectoAgregarParameters {
    private Long proyectoId;
}
