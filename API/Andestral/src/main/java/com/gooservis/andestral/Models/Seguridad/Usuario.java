package com.gooservis.andestral.Models.Seguridad;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.gooservis.andestral.Models.BaseVersionado;
import java.sql.Timestamp;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Usuario extends BaseVersionado {
    private Long usuarioId;
    private String usuarioUuid;
    @JsonIgnore
    private Long empresaId;
    private String empresa;
    private String nombres;
    private String apellidos;
    private String documento;
    private String correo;
    private String pais;
    private String prefijo;
    private String telefono;
    private Boolean whatsapp;
    private String direccion;
    @JsonIgnore
    private String claveHash;
    private Boolean dosFactores;
    @JsonIgnore
    private Integer intentos;
    @JsonIgnore
    private Timestamp bloqueadoHasta;
    @JsonIgnore
    private String ajustes;
}
