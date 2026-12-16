package com.gooservis.andestral.Parameters.Voz;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VozParameters {
    private Long miembroId;
    private String texto;
    private String voz;
    private List<Turno> historial;

    @Data
    @NoArgsConstructor
    public static class Turno {
        private Boolean delAgente;
        private String texto;
    }
}
