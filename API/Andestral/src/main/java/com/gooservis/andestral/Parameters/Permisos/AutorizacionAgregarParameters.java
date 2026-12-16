package com.gooservis.andestral.Parameters.Permisos;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AutorizacionAgregarParameters {
    private Long miembroId;
    private String titulo;
    private String motivo;
    private Boolean urgente;
    private List<String> cadena;
}
