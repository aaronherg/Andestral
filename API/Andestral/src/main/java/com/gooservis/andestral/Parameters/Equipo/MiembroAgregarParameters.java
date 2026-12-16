package com.gooservis.andestral.Parameters.Equipo;

import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MiembroAgregarParameters {
    private String nombre;
    private Boolean agente;
    private Long rolId;
    private String especialidad;
    private String motorCodigo;
    private String modelo;
    private String modo;
    private String esfuerzo;
    private String instrucciones;
    private Boolean busquedaWeb;
    private BigDecimal limiteTarea;
    private String palabra;
    private String voz;
    private Boolean conectado;
}
