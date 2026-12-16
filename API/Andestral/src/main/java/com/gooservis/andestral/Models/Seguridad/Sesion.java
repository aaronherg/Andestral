package com.gooservis.andestral.Models.Seguridad;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gooservis.andestral.Models.BaseVersionado;
import java.sql.Timestamp;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Sesion extends BaseVersionado {
    private Long sesionId;
    private String sesionUuid;
    @JsonIgnore
    private Long usuarioId;
    @JsonIgnore
    private String jti;
    private String dispositivo;
    private String plataforma;
    private String ip;
    private Timestamp ultimaActividad;
    @JsonIgnore
    private String tokenHuella;
    private boolean actual;
}
