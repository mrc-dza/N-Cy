package com.ncy.utilidades;

import android.content.res.Resources;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

public class UiHelper {

    /** Convierte unidades DP a Píxeles según la densidad de la pantalla. */
    public static int dpAPx(Resources res, int dp) {
        return Math.round(dp * res.getDisplayMetrics().density);
    }

    private static float dpToPx(View v, float dp) {
        return dp * v.getResources().getDisplayMetrics().density;
    }

    private static int getHairlinePx(View v) {
        return Math.max(1, Math.round(0.5f * v.getResources().getDisplayMetrics().density));
    }

    /** Abstracción centralizada para crear fondos rectangulares con bordes (U-11) */
    public static void aplicarFondo(View v, int colorFondo, float radioDp, int colorBorde, int anchoBordePx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(colorFondo);
        d.setCornerRadius(dpToPx(v, radioDp));
        if (anchoBordePx > 0) d.setStroke(anchoBordePx, colorBorde);
        v.setBackground(d);
    }

    // === PRESETS UTILIZADOS POR LA APP ===

    public static void aplicarFondoCard(View v, int color, int borde, float radioEsquinasDp) {
        aplicarFondo(v, color, radioEsquinasDp, borde, Math.round(v.getResources().getDisplayMetrics().density));
    }

    public static void aplicarFondoGrupo(View v, int colorFondo, int colorBorde) {
        aplicarFondo(v, colorFondo, 16f, colorBorde, getHairlinePx(v));
    }

    public static void aplicarFondoPill(View v, int color, Resources res) {
        aplicarFondo(v, color, 12f, 0, 0); // Mantenemos 'res' en la firma para no romper MainActivity
    }
    
    public static void aplicarFondoCirculo(View v, int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        v.setBackground(d);
    }
}