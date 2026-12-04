package com.ncy.utilidades;

import java.util.Locale;

public class Mayusculas {
    public static String aplicar(String texto, boolean aMayusculas) {
        if (texto == null || texto.isEmpty()) return texto;
        // K-14: Usar Locale.ROOT evita conversiones erróneas en idiomas como el turco
        return aMayusculas ? texto.toUpperCase(Locale.ROOT) : texto.toLowerCase(Locale.ROOT);
    }
}