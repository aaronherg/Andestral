package com.gooservis.andestral.Models.Motores;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gooservis.andestral.Models.BaseVersionado;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Motor extends BaseVersionado {
    private Long motorId;
    private String motorUuid;
    @JsonIgnore
    private Long empresaId;
    private String codigo;
    private String acceso;
    private Long estacionId;
    @JsonIgnore
    private String claveCifrada;
    private String pista;
    private String organizacion;
    private String proyectoExterno;
    private BigDecimal limiteMensual;
    private BigDecimal gastado;
    private Boolean conectado;
    private List<String> modelosDisponibles;
    private List<String> habilitados;
    private String nombre;
    private String empresa;
    private String programa;
    private List<String> modelos;
    private List<String> esfuerzos;
    private List<List<String>> modos;
}
