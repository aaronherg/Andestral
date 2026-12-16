package com.gooservis.andestral.Models.Proyectos;

import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Nota extends BaseVersionado {
    private Long notaId;
    private Long tareaId;
    private Long miembroId;
    private String texto;
    private Boolean cambio;
}
