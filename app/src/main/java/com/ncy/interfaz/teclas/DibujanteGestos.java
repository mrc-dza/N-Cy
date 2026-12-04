package com.ncy.interfaz.teclas;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import com.ncy.estado.EstadoTeclado;
import com.ncy.modelo.DireccionGesto;
import com.ncy.modelo.InfoVisual;
import com.ncy.modelo.Tecla;
import com.ncy.utilidades.TemaVisual;

public class DibujanteGestos {

    private final Paint pinturaGesto;
    private final Paint pinturaGestoActivo;
    private final CacheDrawables cache;
    private final ResolvedorIconoIme resolvedorIme;
    private final float densidad;
    private final float[] coordsReusables = new float[2];
    private TemaVisual tema;
    private final GestorAparienciaTecla gestorApariencia;

    public DibujanteGestos(Paint pinturaGesto, Paint pinturaGestoActivo,
                        CacheDrawables cache, ResolvedorIconoIme resolvedorIme, 
                        float densidad, TemaVisual tema, 
                        GestorAparienciaTecla gestorApariencia) {  
        this.pinturaGesto      = pinturaGesto;
        this.pinturaGestoActivo = pinturaGestoActivo;
        this.cache             = cache;
        this.resolvedorIme     = resolvedorIme;
        this.densidad          = densidad;
        this.tema              = tema;
        this.gestorApariencia  = gestorApariencia; 
    }

    public void dibujarPistas(Canvas lienzo, Tecla teclaRaiz, EstadoTeclado estado, DireccionGesto gestoEnProgreso) {
        for (DireccionGesto direccion : DireccionGesto.values()) {
            if (direccion != DireccionGesto.CENTRO) {
                dibujarPista(lienzo, teclaRaiz, direccion, estado, direccion == gestoEnProgreso);
            }
        }
    }

    private void dibujarPista(Canvas lienzo, Tecla teclaRaiz, DireccionGesto direccion, EstadoTeclado estado, boolean esPistaActiva) {
        if (teclaRaiz.isGestoOculto(direccion)) return;
        Tecla gesto = teclaRaiz.obtenerGesto(direccion);
        if (gesto == teclaRaiz) return;

        InfoVisual info = gestorApariencia.obtenerInfoVisual(gesto, estado, tema);
        int iconoResId  = resolvedorIme.resolver(info.iconoResId());
        String pista = info.pistaGestoNormal(); 
        
        if (pista.isEmpty() && iconoResId == 0) return;

        float[] coords = calcularCoordenadas(teclaRaiz, direccion);
        configurarAlineacion(direccion);

        if (iconoResId != 0) {
            dibujarIconoPista(lienzo, iconoResId, coords[0], coords[1]);
        } else {
            Paint pintura = esPistaActiva ? pinturaGestoActivo : pinturaGesto;
            lienzo.drawText(pista, coords[0], coords[1], pintura);
        }
    }

    private float[] calcularCoordenadas(Tecla t, DireccionGesto direccion) {
        int rx = t.obtenerX(), ry = t.obtenerY();
        int rw = t.obtenerAncho(), rh = t.obtenerAlto();

        float mx = (tema.getSeparacionColumnas() * densidad) / 2f;
        float my = (tema.getSeparacionFilas()    * densidad) / 2f;

        float vx = rx + mx;
        float vy = ry + my;
        float vw = rw - mx * 2f;
        float vh = rh - my * 2f;

        float padX = vw * 0.15f;
        float padY = vh * 0.05f;

        float xLeft   = vx + padX;
        float xCenter = vx + vw * 0.50f;
        float xRight  = vx + vw - padX;

        float yTop    = vy + padY - pinturaGesto.ascent(); 
        float yMid    = com.ncy.utilidades.TextoUtil.calcularCentroY(pinturaGesto, vy, vh);
        float yBottom = vy + vh - padY - pinturaGesto.descent();

        switch (direccion) {
            case NOROESTE -> { coordsReusables[0] = xLeft;   coordsReusables[1] = yTop;    }
            case NORTE    -> { coordsReusables[0] = xCenter; coordsReusables[1] = yTop;    }
            case NORESTE  -> { coordsReusables[0] = xRight;  coordsReusables[1] = yTop;    }
            case OESTE    -> { coordsReusables[0] = xLeft;   coordsReusables[1] = yMid;    }
            case ESTE     -> { coordsReusables[0] = xRight;  coordsReusables[1] = yMid;    }
            case SUROESTE -> { coordsReusables[0] = xLeft;   coordsReusables[1] = yBottom; }
            case SUR      -> { coordsReusables[0] = xCenter; coordsReusables[1] = yBottom; }
            case SURESTE  -> { coordsReusables[0] = xRight;  coordsReusables[1] = yBottom; }
            default       -> { coordsReusables[0] = 0;       coordsReusables[1] = 0;       }
        }
        return coordsReusables;
    }

    private void configurarAlineacion(DireccionGesto direccion) {
        Paint.Align alineacion = switch (direccion) {
            case NORTE, SUR          -> Paint.Align.CENTER;
            case NORESTE, ESTE, SURESTE -> Paint.Align.RIGHT;
            default                  -> Paint.Align.LEFT;
        };
        pinturaGesto.setTextAlign(alineacion);
        pinturaGestoActivo.setTextAlign(alineacion);
    }
        
    private void dibujarIconoPista(Canvas lienzo, int resId, float coordX, float coordY) {
        Drawable icono = cache.obtener(resId, pinturaGesto.getColor());
        if (icono == null) return;
        int iw = (int) (icono.getIntrinsicWidth()  * 0.8f);
        int ih = (int) (icono.getIntrinsicHeight() * 0.8f);
        float left = coordX;
        Paint.Align alineacion = pinturaGesto.getTextAlign();
        if (alineacion == Paint.Align.CENTER) left = coordX - iw / 2f;
        else if (alineacion == Paint.Align.RIGHT) left = coordX - iw;

        float top = coordY - ih * 0.85f;
        icono.setBounds((int) left, (int) top, (int)(left + iw), (int)(top + ih));
        icono.draw(lienzo);
    }

    public void actualizar(Paint gesto, Paint gestoActivo, TemaVisual tema) {
        this.pinturaGesto.set(gesto);
        this.pinturaGestoActivo.set(gestoActivo);
        this.tema = tema;
    }
}