package com.gooservis.andestral.Parameters.Equipo;

import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RolAgregarParameters {
    private String nombre;
    private String descripcion;
    private Map<String, String> acciones;
}
