package com.gooservis.andestral.Parameters.Equipo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MiembroActualizarParameters extends MiembroAgregarParameters {
    private Long miembroId;
}
