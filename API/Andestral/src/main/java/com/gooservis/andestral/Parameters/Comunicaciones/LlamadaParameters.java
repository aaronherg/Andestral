package com.gooservis.andestral.Parameters.Comunicaciones;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LlamadaParameters {
    private Long miembroId;
    private String motivo;
    private String tipo;
    private Integer segundos;
    private String resumen;
}
