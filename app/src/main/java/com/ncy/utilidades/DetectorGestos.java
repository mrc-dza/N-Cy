package com.ncy.utilidades;
import com.ncy.modelo.DireccionGesto;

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



    public DireccionGesto evaluarGesto(float xInicial, float yInicial, float xFinal, float yFinal) {
        if (!superoUmbral(xInicial, yInicial, xFinal, yFinal)) return DireccionGesto.CENTRO;
        float deltaX = xFinal - xInicial;
        float deltaY = yFinal - yInicial;

        double angulo = Math.toDegrees(Math.atan2(deltaY, deltaX));
        return determinarIndicePorAngulo(angulo);
    }

    private float distanciaSq(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1, dy = y2 - y1;
        return dx * dx + dy * dy;
    }

    private DireccionGesto determinarIndicePorAngulo(double angulo) {
        // Convertimos cualquier ángulo negativo a positivo (0 a 360 grados)
        if (angulo < 0) {
            angulo += 360.0;
        }
        
        int octante = (int) Math.round(angulo / 45.0);
        
        return switch (octante) {
            case 0, 8 -> DireccionGesto.ESTE;      // Equivale a key6
            case 1    -> DireccionGesto.SURESTE;   // Equivale a key4
            case 2    -> DireccionGesto.SUR;       // Equivale a key8
            case 3    -> DireccionGesto.SUROESTE;  // Equivale a key3
            case 4    -> DireccionGesto.OESTE;     // Equivale a key5
            case 5    -> DireccionGesto.NOROESTE;  // Equivale a key1
            case 6    -> DireccionGesto.NORTE;     // Equivale a key7
            case 7    -> DireccionGesto.NORESTE;   // Equivale a key2
            default   -> DireccionGesto.CENTRO;    // Equivale a key0
        };
    }

}