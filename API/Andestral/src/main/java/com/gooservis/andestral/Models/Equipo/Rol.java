package com.gooservis.andestral.Models.Equipo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Rol extends BaseVersionado {
    private Long rolId;
    private String rolUuid;
    @JsonIgnore
    private Long empresaId;
    private String nombre;
    private String descripcion;
    private Map<String, String> acciones;
}
