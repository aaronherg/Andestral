package com.gooservis.andestral.Models.Seguridad;

import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Acceso extends BaseVersionado {
    private Long accesoId;
    private String accesoUuid;
    private String equipo;
    private String metodo;
    private String lugar;
    private Boolean permitido;
}
