package com.gooservis.andestral.Parameters.Estaciones;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EstacionActualizarParameters extends EstacionAgregarParameters {
    private Long estacionId;
}
