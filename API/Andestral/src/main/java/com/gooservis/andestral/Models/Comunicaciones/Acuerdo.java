package com.gooservis.andestral.Models.Comunicaciones;

import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Acuerdo extends BaseVersionado {
    private Long acuerdoId;
    private Long reunionId;
    private Long miembroId;
    private String texto;
}
