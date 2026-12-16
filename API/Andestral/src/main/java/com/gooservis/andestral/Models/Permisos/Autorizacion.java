package com.gooservis.andestral.Models.Permisos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Autorizacion extends BaseVersionado {
    private Long autorizacionId;
    private String autorizacionUuid;
    @JsonIgnore
    private Long empresaId;
    private Long miembroId;
    private String titulo;
    private String motivo;
    private Boolean urgente;
    private List<String> cadena;
    private String estadoAutorizacion;
    private String nota;
}
