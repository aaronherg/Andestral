package com.gooservis.andestral.Models.Equipo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Miembro extends BaseVersionado {
    private Long miembroId;
    private String miembroUuid;
    @JsonIgnore
    private Long empresaId;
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
