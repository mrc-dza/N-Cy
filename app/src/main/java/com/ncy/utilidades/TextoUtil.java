package com.ncy.utilidades;

import android.graphics.Paint;

public class TextoUtil {
    /** 
     * Calcula la coordenada Y exacta para centrar texto verticalmente 
     * dentro de un espacio dado, neutralizando el ascent/descent de la fuente.
     */
    public static float calcularCentroY(Paint pintura, float yTop, float altoContenedor) {
        return yTop + (altoContenedor / 2f) - ((pintura.descent() + pintura.ascent()) / 2f);
    }
}