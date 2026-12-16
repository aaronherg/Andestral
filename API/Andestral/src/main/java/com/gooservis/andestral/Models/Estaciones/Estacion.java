package com.gooservis.andestral.Models.Estaciones;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import java.sql.Timestamp;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Estacion extends BaseVersionado {
    private Long estacionId;
    private String estacionUuid;
    @JsonIgnore
    private Long empresaId;
    private String nombre;
    private String sistema;
    private List<String> motores;
    private Boolean conectada;
    private Timestamp ultimaConexion;
}
