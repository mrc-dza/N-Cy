package com.ncy.interfaz;

import android.content.Context;
import com.ncy.modelo.Tecla;
import com.ncy.utilidades.Constantes;

public class MotorSlider {

    private final float umbralSliderX;
    private final float umbralSliderY;

    private static final int GESTO_IZQUIERDA = 5;
    private static final int GESTO_DERECHA   = 6;
    private static final int GESTO_ARRIBA    = 7;
    private static final int GESTO_ABAJO     = 8;

    private float ultimoX;
    private float ultimoY;
    private boolean activo = false;

    public interface OnSliderListener {
        void onSlider(Tecla tecla, int indiceGesto);
    }

    private final OnSliderListener listener;

    public MotorSlider(Context contexto, OnSliderListener listener) {
        this.listener = listener;
        float densidad = contexto.getResources().getDisplayMetrics().density;
        
        // Horizontal rápido (7dp) para el cursor, Vertical más rígido (20dp) para evitar errores
        this.umbralSliderX = 7f * densidad; 
        this.umbralSliderY = 20f * densidad; 
    }

    public void reiniciar(float x, float y) {
        this.ultimoX = x;
        this.ultimoY = y;
        this.activo  = false;
    }

    public boolean isActivo() { 
        return activo;
    }

    public boolean evaluar(float xActual, float yActual, Tecla teclaActiva) {
        if (teclaActiva == null) return false;

        float deltaX = xActual - ultimoX;
        float deltaY = yActual - ultimoY;

        if (Math.abs(deltaX) > umbralSliderX) {
            return despacharSlider(teclaActiva, deltaX > 0 ? GESTO_DERECHA : GESTO_IZQUIERDA, xActual, ultimoY);
        }

        if (Math.abs(deltaY) > umbralSliderY) {
            return despacharSlider(teclaActiva, deltaY > 0 ? GESTO_ABAJO : GESTO_ARRIBA, ultimoX, yActual);
        }

        return false;
    }

    private boolean despacharSlider(Tecla teclaActiva, int indiceGesto, float nuevoX, float nuevoY) {
        int codigoDestino = teclaActiva.obtenerGesto(indiceGesto).obtenerCodigo();

        if (esCodigoSlider(codigoDestino)) {
            listener.onSlider(teclaActiva, indiceGesto);
            this.ultimoX = nuevoX;
            this.ultimoY = nuevoY;
            this.activo = true;
            return true;
        }
        return false;
    }

    private boolean esCodigoSlider(int codigo) {
        return codigo == Constantes.CODIGO_CURSOR_IZQUIERDA
            || codigo == Constantes.CODIGO_CURSOR_DERECHA
            || codigo == Constantes.CODIGO_CURSOR_ARRIBA
            || codigo == Constantes.CODIGO_CURSOR_ABAJO;
    }
}