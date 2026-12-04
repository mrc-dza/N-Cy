package com.ncy.modelo;

public record InfoVisual(
    int     colorFondo,
    String  texto,
    boolean usarPinturaEspecial,
    int     iconoResId,
    String  pistaGestoNormal,
    Integer colorTextoPersonalizado
) {
    public InfoVisual {
        texto = (texto != null) ? texto : "";
        pistaGestoNormal = (pistaGestoNormal != null) ? pistaGestoNormal : texto;
    }

    // Fábrica estándar: trunca a 3 caracteres con protección para pares subrogados (emojis)
    public static InfoVisual of(int colorFondo, String texto, boolean usarPinturaEspecial, int iconoResId) {
        String pista = texto;
        if (texto != null && texto.length() > 3) {
            // Si el índice 2 es la primera parte de un par, cortamos en 4 para no partir el emoji
            if (Character.isHighSurrogate(texto.charAt(2))) {
                pista = texto.substring(0, Math.min(4, texto.length()));
            } else {
                pista = texto.substring(0, 3);
            }
        }
        return new InfoVisual(colorFondo, texto, usarPinturaEspecial, iconoResId, pista, null); 
    }

    public static InfoVisual of(int colorFondo, String texto, boolean usarPinturaEspecial) {
        return of(colorFondo, texto, usarPinturaEspecial, 0);
    }
    
}