package com.gooservis.andestral.Models.Equipo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Regla extends BaseVersionado {
    private Long reglaId;
    private String reglaUuid;
    @JsonIgnore
    private Long empresaId;
    private String titulo;
    private String detalle;
    private Boolean activa;
}
