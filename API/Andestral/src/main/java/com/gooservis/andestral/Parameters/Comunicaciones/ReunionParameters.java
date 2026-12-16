package com.gooservis.andestral.Parameters.Comunicaciones;

import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReunionParameters {
    private Long reunionId;
    private Long miembroId;
    private String titulo;
    private LocalDate fecha;
    private String hora;
    private List<String> temas;
    private List<Long> participantes;
    private String texto;
}
