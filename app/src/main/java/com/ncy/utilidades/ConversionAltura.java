package com.ncy.utilidades;

public class ConversionAltura {
    // El slider tendrá 100 pasos (de 0 a 100)
    private static final int SEEKBAR_MAX = 100;
    // El porcentaje mínimo (cuando el slider está en 0) será 50%
    private static final int PORCENTAJE_BASE = 50;

    public static int pxAPorcentaje(int px, int base) {
        return Math.round((px / (float) base) * 100);
    }

    public static int porcentajeAProgreso(int pct) {
        // Restamos la base para mapear el porcentaje (50-150) al progreso del slider (0-100)
        return Math.max(0, Math.min(pct - PORCENTAJE_BASE, SEEKBAR_MAX));
    }

    public static int progresoAPorcentaje(int progreso) {
        // Sumamos la base para convertir el progreso del slider (0-100) a porcentaje (50-150)
        return progreso + PORCENTAJE_BASE;
    }

    public static int getMax() { 
        return SEEKBAR_MAX; 
    }
}