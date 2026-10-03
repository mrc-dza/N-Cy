package com.ncy.modelo;

public abstract class TeclaConEtiqueta extends Tecla {
    private final String etiqueta;

    protected TeclaConEtiqueta(int codigo, String etiqueta) {
        super(codigo);
        this.etiqueta = etiqueta;
    }

    public String obtenerEtiqueta() {
        return etiqueta;
    }
}