package com.gooservis.andestral.Models.Comunicaciones;

import com.gooservis.andestral.Models.BaseVersionado;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Reunion extends BaseVersionado {
    private Long reunionId;
    private String reunionUuid;
    private String titulo;
    private LocalDate fecha;
    private String hora;
    private String temas;
    private Boolean pasada;
    private List<Long> participantes;
    private List<Acuerdo> acuerdos;
}
