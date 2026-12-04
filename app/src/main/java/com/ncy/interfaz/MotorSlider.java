package com.ncy.interfaz;

import android.content.Context;
import com.ncy.modelo.Tecla;
import com.ncy.modelo.DireccionGesto;

public class MotorSlider {

    private final float umbralSliderX;
    private final float umbralSliderY;

    private float ultimoX;
    private float ultimoY;
    private boolean activo = false;

    public interface OnSliderListener {
        void onSlider(Tecla tecla, DireccionGesto direccionGesto);
    }

    private final OnSliderListener listener;

    public MotorSlider(Context contexto, OnSliderListener listener) {
        this.listener = listener;
        float densidad = contexto.getResources().getDisplayMetrics().density;
        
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

        if (activo) {
            if (Math.abs(deltaX) > umbralSliderX) {
                return despacharSlider(teclaActiva, deltaX > 0 ? DireccionGesto.ESTE : DireccionGesto.OESTE, xActual, ultimoY);
            }
            if (Math.abs(deltaY) > umbralSliderY) {
                return despacharSlider(teclaActiva, deltaY > 0 ? DireccionGesto.SUR : DireccionGesto.NORTE, ultimoX, yActual);
            }
            return false;
        }

        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            if (Math.abs(deltaX) > umbralSliderX) {
                return despacharSlider(teclaActiva, deltaX > 0 ? DireccionGesto.ESTE : DireccionGesto.OESTE, xActual, ultimoY);
            }
        } else {
            if (Math.abs(deltaY) > umbralSliderY) {
                return despacharSlider(teclaActiva, deltaY > 0 ? DireccionGesto.SUR : DireccionGesto.NORTE, ultimoX, yActual);
            }
        }

        return false;
    }

    private boolean despacharSlider(Tecla teclaActiva, DireccionGesto direccionGesto, float nuevoX, float nuevoY) {
        int codigoDestino = teclaActiva.obtenerGesto(direccionGesto).obtenerCodigo();

        if (com.ncy.modelo.AccionTecla.porCodigo(codigoDestino).isSlider()) {
            listener.onSlider(teclaActiva, direccionGesto);
            this.ultimoX = nuevoX;
            this.ultimoY = nuevoY;
            this.activo = true;
            return true;
        }
        return false;
    }
}