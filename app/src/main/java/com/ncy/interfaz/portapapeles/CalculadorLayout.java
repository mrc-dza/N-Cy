package com.ncy.interfaz.portapapeles;

import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class CalculadorLayout {

    public final int PADDING_H;
    public final int PADDING_V;
    public final int ANCHO_BOTON;
    public final int ALTO_SECCION;
    public final int ESPACIO_ENTRE;

    public static final int MAX_LINEAS_FIJO = 4;
    public static final int MAX_LINEAS_TEMP = 10;
    private static final int MAX_CHARS_LAYOUT = 500;

    private final TextPaint pinturaTexto;
    private int[] altoTemporales = new int[0];
    private int[] altoFijados = new int[0];

    // Ahora guardamos StaticLayouts pre-renderizados en C++
    private final List<StaticLayout> layoutsTemporales = new ArrayList<>();
    private final List<StaticLayout> layoutsFijadas = new ArrayList<>();

    public List<StaticLayout> getLayoutsTemporales() { return layoutsTemporales; }
    public List<StaticLayout> getLayoutsFijadas() { return layoutsFijadas; }

    public CalculadorLayout(TextPaint pinturaTexto, float densidad) {
        this.pinturaTexto = new TextPaint(pinturaTexto);

        this.PADDING_H = (int) (24 * densidad);
        this.PADDING_V = (int) (6 * densidad);
        this.ANCHO_BOTON = (int) (48 * densidad);
        this.ALTO_SECCION = (int) (30 * densidad);
        this.ESPACIO_ENTRE = (int) (4 * densidad);
    }

    private static int limiteSeguro(String texto) {
        int len = texto.length();
        if (len <= MAX_CHARS_LAYOUT) return len;
        return Character.isHighSurrogate(texto.charAt(MAX_CHARS_LAYOUT - 1))
                ? MAX_CHARS_LAYOUT - 1
                : MAX_CHARS_LAYOUT;
    }

    public void recalcular(List<String> temps, List<String> fijos, int anchoVista) {
        int anchoTexto = (int) anchoTexto(anchoVista);

        altoTemporales = new int[temps.size()];
        layoutsTemporales.clear();
        for (int i = 0; i < temps.size(); i++) {
            String item = temps.get(i);
            StaticLayout sl = StaticLayout.Builder
                .obtain(item, 0, limiteSeguro(item), pinturaTexto, anchoTexto)
                .setMaxLines(MAX_LINEAS_TEMP)
                .setEllipsize(TextUtils.TruncateAt.END)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build();
            layoutsTemporales.add(sl);
            altoTemporales[i] = PADDING_V * 2 + sl.getHeight();
        }

        altoFijados = new int[fijos.size()];
        layoutsFijadas.clear();
        for (int i = 0; i < fijos.size(); i++) {
            String item = fijos.get(i);
            StaticLayout sl = StaticLayout.Builder
                .obtain(item, 0, limiteSeguro(item), pinturaTexto, anchoTexto)
                .setMaxLines(MAX_LINEAS_FIJO)
                .setEllipsize(TextUtils.TruncateAt.END)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build();
            layoutsFijadas.add(sl);
            altoFijados[i] = PADDING_V * 2 + sl.getHeight();
        }
    }

    public int altoTotal(int totalTemps, int totalFijos) {
        int alto = 0;
        for (int h : altoTemporales) alto += h + ESPACIO_ENTRE;
        if (totalFijos > 0) {
            alto += ALTO_SECCION;
            for (int h : altoFijados) alto += h + ESPACIO_ENTRE;
        }
        return alto;
    }

    public int[] getAltoTemporales() { return altoTemporales; }
    public int[] getAltoFijados() { return altoFijados; }

    public enum Zona { TEMPORAL, FIJADO, NINGUNA }
    public record ResultadoToque(Zona zona, int indice, boolean tocoBoton) {}

    public ResultadoToque resolverToque(float x, float y, int totalTemps, int totalFijos, int anchoVista) {
        float posY = 0;
        for (int i = 0; i < altoTemporales.length && i < totalTemps; i++) {
            float bottom = posY + altoTemporales[i];
            if (y >= posY && y < bottom) {
                return new ResultadoToque(Zona.TEMPORAL, i, tocoBoton(x, anchoVista));
            }
            posY = bottom + ESPACIO_ENTRE;
        }

        if (totalFijos > 0) {
            posY += ALTO_SECCION;
            for (int i = 0; i < altoFijados.length && i < totalFijos; i++) {
                float bottom = posY + altoFijados[i];
                if (y >= posY && y < bottom) {
                    return new ResultadoToque(Zona.FIJADO, i, tocoBoton(x, anchoVista));
                }
                posY = bottom + ESPACIO_ENTRE;
            }
        }
        return new ResultadoToque(Zona.NINGUNA, -1, false);
    }

    public float anchoTexto(int anchoVista) {
        return Math.max(1, anchoVista - PADDING_H * 2 - ANCHO_BOTON - (PADDING_V * 2));
    }

    private boolean tocoBoton(float x, int anchoVista) {
        return x >= anchoVista - PADDING_H - ANCHO_BOTON;
    }
}