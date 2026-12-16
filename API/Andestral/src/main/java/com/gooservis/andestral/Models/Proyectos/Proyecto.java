package com.gooservis.andestral.Models.Proyectos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Proyecto extends BaseVersionado {
    private Long proyectoId;
    private String proyectoUuid;
    @JsonIgnore
    private Long empresaId;
    private String nombre;
    private String objetivo;
    private LocalDate fechaInicio;
    private LocalDate fechaEntrega;
    private Long estacionId;
    private Boolean revisionObligatoria;
    private Boolean autonomo;
    private List<Long> integrantes;
}
