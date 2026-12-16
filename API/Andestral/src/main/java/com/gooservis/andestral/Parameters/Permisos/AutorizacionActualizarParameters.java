package com.gooservis.andestral.Parameters.Permisos;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AutorizacionActualizarParameters extends AutorizacionAgregarParameters {
    private Long autorizacionId;
}
