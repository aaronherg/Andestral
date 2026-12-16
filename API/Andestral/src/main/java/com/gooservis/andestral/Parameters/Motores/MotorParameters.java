package com.gooservis.andestral.Parameters.Motores;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MotorParameters {
    private String codigo;
    private String acceso;
    private Long estacionId;
    private String clave;
    private String organizacion;
    private String proyectoExterno;
    private BigDecimal limiteMensual;
    private List<String> habilitados;
}
