package com.ncy.utilidades;

import com.ncy.modelo.Tecla;
import java.util.List;

public class DistribuidorFilas {
    
    /**
     * Calcula y asigna (X, Y, Ancho, Alto) a cada tecla de una fila 
     * respetando sus pesos relativos.
     */
    public static void distribuir(List<Tecla> fila, int anchoPantalla, int posY, int altoFila) {
        if (fila == null || fila.isEmpty()) return;

        float totalPesos = 0f;
        for (Tecla t : fila) totalPesos += t.obtenerPeso();

        float anchoUnidad = (float) anchoPantalla / totalPesos;
        int posX = 0;

        for (int i = 0; i < fila.size(); i++) {
            Tecla t = fila.get(i);
            // La última tecla toma el espacio restante para evitar huecos por redondeo
            int ancho = (i == fila.size() - 1) ? (anchoPantalla - posX) : Math.round(anchoUnidad * t.obtenerPeso());
            t.aplicarGeometria(posX, posY, ancho, altoFila);
            posX += ancho;
        }
    }
}