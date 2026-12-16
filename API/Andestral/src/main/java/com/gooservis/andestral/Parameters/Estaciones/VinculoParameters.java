package com.gooservis.andestral.Parameters.Estaciones;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VinculoParameters {
    private String codigo;
    private String nombre;
    private String sistema;
    private List<String> motores;
    private Long estacionId;
    private List<Long> proyectos;
}
