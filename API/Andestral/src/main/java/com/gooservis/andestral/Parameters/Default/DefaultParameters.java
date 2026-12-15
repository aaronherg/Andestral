package com.gooservis.andestral.Parameters.Default;

import lombok.Data;
import lombok.EqualsAndHashCode;

public final class DefaultParameters {
    private DefaultParameters() {}

    @Data
    public static class Add {
        private String nombre;
        private String descripcion;
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class Update extends Add {
        private String defaultUuid;
        private String estado;
    }

    @Data
    public static class Id {
        private Long defaultId;
    }
}
