package com.gooservis.andestral.Models.Proyectos;

import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Paso extends BaseVersionado {
    private Long pasoId;
    private Long tareaId;
    private String texto;
    private Boolean hecho;
}
