package com.ncy.utilidades;

import android.content.Context;

public class DetectorGestos {

    private final int umbralMinimoPx;
    private final int umbralMinimoSq;
    private final int umbralConfirmacionSq;

    public DetectorGestos(Context contexto) {
        float densidad = contexto.getResources().getDisplayMetrics().density;
        // 15dp para iniciar gesto, 30dp para confirmarlo
        this.umbralMinimoPx = Math.round(15f * densidad); 
        int umbralConfirmacionPx = Math.round(30f * densidad);

        this.umbralMinimoSq = umbralMinimoPx * umbralMinimoPx;
        this.umbralConfirmacionSq = umbralConfirmacionPx * umbralConfirmacionPx;
    }

    public int getUmbralMinimoPx() {
        return umbralMinimoPx;
    }

    public boolean superoUmbral(float xInicial, float yInicial, float xActual, float yActual) {
        return distanciaSq(xInicial, yInicial, xActual, yActual) >= umbralMinimoSq;
    }

    public boolean superoUmbralConfirmacion(float xInicial, float yInicial, float xActual, float yActual) {
        return distanciaSq(xInicial, yInicial, xActual, yActual) >= umbralConfirmacionSq;
    }

    public int evaluarGesto(float xInicial, float yInicial, float xFinal, float yFinal) {
        if (!superoUmbral(xInicial, yInicial, xFinal, yFinal)) return 0;
        float deltaX = xFinal - xInicial;
        float deltaY = yFinal - yInicial;

        double angulo = Math.toDegrees(Math.atan2(deltaY, deltaX));
        return determinarIndicePorAngulo(angulo);
    }

    private float distanciaSq(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1, dy = y2 - y1;
        return dx * dx + dy * dy;
    }

    private int determinarIndicePorAngulo(double angulo) {
        int octante = (int) Math.round(angulo / 45.0);
        return switch (octante) {
            case 0       -> 6; case 1       -> 4; case 2       -> 8; case 3       -> 3;
            case 4, -4   -> 5; case -3      -> 1; case -2      -> 7; case -1      -> 2;
            default      -> 0;
        };
    }
}