package com.gooservis.andestral.Models.Permisos;

import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Registro extends BaseVersionado {
    private Long registroId;
    private String quien;
    private String accion;
}
