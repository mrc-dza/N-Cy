package com.ncy.modelo;

public enum DireccionGesto {
    CENTRO(0),
    NOROESTE(1),
    NORESTE(2),
    SUROESTE(3),
    SURESTE(4),
    OESTE(5),
    ESTE(6),
    NORTE(7),
    SUR(8);

    private final int valor;

    DireccionGesto(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }

    public static DireccionGesto porValor(int valor) {
        for (DireccionGesto d : values()) {
            if (d.valor == valor) return d;
        }
        return CENTRO;
    }
}