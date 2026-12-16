package com.gooservis.andestral.Parameters.Permisos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RespuestaParameters {
    private Long autorizacionId;
    private Boolean aprobar;
    private String nota;
}
