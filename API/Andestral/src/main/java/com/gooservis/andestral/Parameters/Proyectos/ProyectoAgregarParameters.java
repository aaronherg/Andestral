package com.gooservis.andestral.Parameters.Proyectos;

import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProyectoAgregarParameters {
    private String nombre;
    private String objetivo;
    private LocalDate fechaInicio;
    private LocalDate fechaEntrega;
    private Long estacionId;
    private Boolean revisionObligatoria;
    private Boolean autonomo;
    private List<Long> integrantes;
}
