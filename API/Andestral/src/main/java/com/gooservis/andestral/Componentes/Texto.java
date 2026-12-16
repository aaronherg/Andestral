package com.gooservis.andestral.Componentes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

public final class Texto {
    private Texto() {
    }

    public static String unir(List<String> lista) {
        if (lista == null) return null;
        return String.join("\n", lista.stream().filter(v -> v != null && !v.isBlank()).map(String::trim).toList());
    }

    public static List<String> separar(String valor) {
        if (valor == null || valor.isBlank()) return List.of();
        return Arrays.stream(valor.split("\n")).map(String::trim).filter(v -> !v.isEmpty()).toList();
    }

    public static String limpio(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static String huella(String valor) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 no está disponible", error);
        }
    }
}
