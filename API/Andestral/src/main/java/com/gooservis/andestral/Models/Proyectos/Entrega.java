package com.gooservis.andestral.Models.Proyectos;

import com.gooservis.andestral.Models.BaseVersionado;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Entrega extends BaseVersionado {
    private Long entregaId;
    private Long proyectoId;
    private Long tareaId;
    private Long miembroId;
    private String rama;
    private String resumen;
    private String archivos;
    private Integer agregadas;
    private Integer quitadas;
    private String estadoEntrega;
    private String motivo;
    private String diferencias;
}
