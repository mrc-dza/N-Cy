package com.ncy.estado;

public enum ModoTeclado {
    LETRAS("qwerty"),
    SIMBOLOS("simbolos"),
    NUMEROS("numeros"),
    PORTAPAPELES("portapapeles"),
    EMOJIS("");

    public final String archivoXml;

    ModoTeclado(String archivoXml) {
        this.archivoXml = archivoXml;
    }
}