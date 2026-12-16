package com.gooservis.andestral.Parameters.Equipo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ReglaActualizarParameters extends ReglaAgregarParameters {
    private Long reglaId;
}
