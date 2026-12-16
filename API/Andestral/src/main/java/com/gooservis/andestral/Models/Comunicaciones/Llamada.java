package com.gooservis.andestral.Models.Comunicaciones;

import com.gooservis.andestral.Models.BaseVersionado;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Llamada extends BaseVersionado {
    private Long llamadaId;
    private String llamadaUuid;
    private Long miembroId;
    private String motivo;
    private String tipo;
    private Integer segundos;
    private String resumen;
    private List<Frase> frases;
}
