package com.ncy.interfaz.portapapeles;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import com.ncy.utilidades.TemaVisual;

import java.util.List;

import android.text.StaticLayout;
import android.text.TextPaint;

public class DibujanteLista {

    private final CalculadorLayout calculador;
    private final float densidadGrafica;
    private final TextPaint pinturaTexto;
    private final Paint pinturaSeparador;
    private final Paint pinturaSeccion;
    private final Paint pinturaVacio;
    private final Paint pinturaFondoPresionado;
    private final Paint pinturaFondoFijadoPresionado;
    private final Drawable iconoPin;
    private final Drawable iconoBasurero;
    private final String textoVacio;
    private final String textoFijados;

    // Objeto reutilizable para evitar instanciaciones en el ciclo de dibujo (Mejora de RAM)
    private final Rect areaVisible = new Rect();

    public DibujanteLista(CalculadorLayout calculador,
                          Drawable iconoPin,
                          Drawable iconoBasurero,
                          TemaVisual tema,
                          float densidadGrafica, 
                          float densidadTexto,
                          String textoVacio,
                          String textoFijados) { 
                          
        this.calculador = calculador;
        this.iconoPin = iconoPin;
        this.iconoBasurero = iconoBasurero;
        this.densidadGrafica = densidadGrafica;
        this.textoVacio = textoVacio;
        this.textoFijados = textoFijados;

        this.pinturaTexto = FabricaPinturas.texto(tema, densidadTexto);
        this.pinturaSeparador = FabricaPinturas.separador(tema, densidadGrafica);
        this.pinturaSeccion = FabricaPinturas.seccion(tema, densidadTexto);
        this.pinturaVacio = FabricaPinturas.vacio(tema, densidadTexto);
        this.pinturaFondoPresionado = FabricaPinturas.fondoPresionado(tema);
        this.pinturaFondoFijadoPresionado = FabricaPinturas.fondoFijadoPresionado(tema);
    }

    public Paint obtenerPinturaTexto() { 
        return pinturaTexto;
    }
    
    public void dibujarTodo(Canvas canvas, int ancho,
                             List<String> temps, List<String> fijos,
                             int itemPresionado, boolean presionandoFijado) {

        if (temps.isEmpty() && fijos.isEmpty()) {
            canvas.drawText(textoVacio, ancho / 2f, 70f, pinturaVacio);
            return;
        }
        
        // Obtenemos los límites exactos de lo que el usuario está viendo en este instante
        canvas.getClipBounds(areaVisible);

        int[] altosTemp = calculador.getAltoTemporales();
        int[] altosFijo = calculador.getAltoFijados();
        
        List<StaticLayout> layoutsTemps = calculador.getLayoutsTemporales();
        List<StaticLayout> layoutsFijas = calculador.getLayoutsFijadas();
        
        float anchoTexto = calculador.anchoTexto(ancho);
        float posY = 0;
        
        // 1. DIBUJAR TEMPORALES
        for (int i = 0; i < temps.size(); i++) {
            float bottomY = posY + altosTemp[i];
            
            // CULLING: Solo dibujamos si el elemento toca el área visible de la pantalla
            if (bottomY >= areaVisible.top && posY <= areaVisible.bottom) {
                boolean presionado = !presionandoFijado && i == itemPresionado;
                dibujarItem(canvas, ancho, posY,
                        layoutsTemps.get(i), altosTemp[i], anchoTexto, presionado,
                        iconoPin, pinturaFondoPresionado);
                dibujarLinea(canvas, ancho, bottomY + calculador.ESPACIO_ENTRE / 2f);
            }
            posY = bottomY + calculador.ESPACIO_ENTRE;
        }

        // 2. DIBUJAR FIJADOS
        if (!fijos.isEmpty()) {
            float bottomEncabezado = posY + calculador.ALTO_SECCION;
            
            if (bottomEncabezado >= areaVisible.top && posY <= areaVisible.bottom) {
                dibujarEncabezadoFijados(canvas, ancho, posY);
            }
            posY = bottomEncabezado;

            for (int i = 0; i < fijos.size(); i++) {
                float bottomY = posY + altosFijo[i];
                
                // CULLING: Solo dibujamos si toca el área visible
                if (bottomY >= areaVisible.top && posY <= areaVisible.bottom) {
                    boolean presionado = presionandoFijado && i == itemPresionado;
                    dibujarItem(canvas, ancho, posY,
                            layoutsFijas.get(i), altosFijo[i], anchoTexto, presionado,
                            iconoBasurero, pinturaFondoFijadoPresionado);
                    dibujarLinea(canvas, ancho, bottomY + calculador.ESPACIO_ENTRE / 2f);
                }
                posY = bottomY + calculador.ESPACIO_ENTRE;
            }
        }
    }

    private float dibujarItem(Canvas canvas, int ancho, float top,
                              StaticLayout staticLayout, int altoItem,
                              float anchoTexto, boolean presionado,
                              Drawable icono, Paint pinturaFondo) {
                              
        if (presionado) canvas.drawRect(0, top, ancho, top + altoItem, pinturaFondo);
        
        canvas.save();
        canvas.translate(calculador.PADDING_H, top + calculador.PADDING_V);
        staticLayout.draw(canvas);
        canvas.restore();
 
        dibujarIcono(canvas, ancho, top, altoItem, icono);
        return top + altoItem;
    }

    private void dibujarLinea(Canvas canvas, int ancho, float y) {
        canvas.drawLine(0, y, ancho, y, pinturaSeparador);
    }

    private void dibujarEncabezadoFijados(Canvas canvas, int ancho, float posY) {
        dibujarLinea(canvas, ancho, posY);
        float textY = posY + calculador.ALTO_SECCION / 2f
                - (pinturaSeccion.descent() + pinturaSeccion.ascent()) / 2f;
        canvas.drawText(textoFijados, calculador.PADDING_H, textY, pinturaSeccion); 
    }

    private void dibujarIcono(Canvas canvas, int ancho, float top, int altoItem, Drawable icono) {
        if (icono == null) return;
        
        int iconSize = (int) (20 * densidadGrafica);
        int iconX = ancho - calculador.PADDING_H - iconSize;
        int iconY = (int)(top + altoItem / 2 - iconSize / 2);
        
        icono.setBounds(iconX, iconY, iconX + iconSize, iconY + iconSize);
        icono.draw(canvas);
    }
}