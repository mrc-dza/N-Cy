package com.ncy.modelo;

// ¡Modelo 100% puro! Sin importaciones de UI, ni temas, ni estados.

public abstract class Tecla {

    private int x, y, ancho, alto;
    private float peso = 1f;
    private float multiplicadorAlto = 1f;

    protected int codigo;
    private int iconoResId = 0;

    private Tecla[]   gestos       = new Tecla[9];
    private boolean[] gestosOcultos = new boolean[9];

    private boolean estiloTransparente = false;
    private boolean repetible = false;

    public Tecla(int codigo) {
        this.codigo    = codigo;
        this.gestos[0] = this;
    }

    public boolean isEstiloTransparente()                      { return estiloTransparente; }
    public void setEstiloTransparente(boolean transparente)    { this.estiloTransparente = transparente; }

    public int obtenerX()     { return x; }
    public int obtenerY()     { return y; }
    public int obtenerAncho() { return ancho; }
    public int obtenerAlto()  { return alto; }

    public void aplicarGeometria(int x, int y, int ancho, int alto) {
        this.x     = x;
        this.y     = y;
        this.ancho = ancho;
        this.alto  = alto;
    }

    public boolean isRepetible() { return repetible; }
    public void setRepetible(boolean repetible) { this.repetible = repetible; }

    public float obtenerPeso()              { return peso; }
    public float obtenerMultiplicadorAlto() { return multiplicadorAlto; }

    public void fijarPeso(float peso)                           { this.peso = peso; }
    public void fijarMultiplicadorAlto(float multiplicadorAlto) { this.multiplicadorAlto = multiplicadorAlto; }

    public int obtenerIconoResId()       { return iconoResId; }
    public void setIconoResId(int resId) { this.iconoResId = resId; }


    public void establecerGesto(DireccionGesto direccion, Tecla teclaGesto) {
        establecerGesto(direccion, teclaGesto, false);
    }

    public void establecerGesto(DireccionGesto direccion, Tecla teclaGesto, boolean oculto) {
        int indice = direccion.getValor();
        if (indice >= 1 && indice <= 8) {
            this.gestos[indice] = teclaGesto;
            this.gestosOcultos[indice] = oculto;
        }
    }

    public boolean isGestoOculto(DireccionGesto direccion) {
        int indice = direccion.getValor();
        if (indice >= 1 && indice <= 8) return gestosOcultos[indice];
        return false;
    }

    public Tecla obtenerGesto(DireccionGesto direccion) {
        int indice = direccion.getValor();
        if (indice < 0 || indice > 8 || gestos[indice] == null) return gestos[0];
        return gestos[indice];
    }

    public int obtenerCodigo() { return codigo; }

    public boolean contiene(int posX, int posY) {
        return posX >= x && posX < x + ancho
            && posY >= y && posY < y + alto;
    }
}