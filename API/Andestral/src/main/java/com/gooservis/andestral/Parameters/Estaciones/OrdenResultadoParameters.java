package com.gooservis.andestral.Parameters.Estaciones;

import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class OrdenResultadoParameters {
    private String ordenId;
    private Boolean correcto;
    private Map<String, Object> datos;
}
