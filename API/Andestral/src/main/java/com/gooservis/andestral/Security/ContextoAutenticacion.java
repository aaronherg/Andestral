package com.gooservis.andestral.Security;

public record ContextoAutenticacion(Long usuarioId, String usuarioUuid, Long empresaId, String tokenJti, String nombre) {
}
