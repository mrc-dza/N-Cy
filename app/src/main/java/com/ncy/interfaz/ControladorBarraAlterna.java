package com.ncy.interfaz;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.animation.DecelerateInterpolator;

import com.ncy.estado.EstadoTeclado;
import com.ncy.interfaz.teclas.DibujanteTecla;
import com.ncy.modelo.DireccionGesto;
import com.ncy.modelo.Tecla;
import com.ncy.utilidades.LectorXML;

import java.util.List;

public class ControladorBarraAlterna {

    private static final float VELOCIDAD_FLING_PX_S = 1000f;
    private static final float VELOCIDAD_LENTA_PX_S = 500f;
    private static final float FACTOR_UMBRAL_DISTANCIA = 2.5f;
    private static final long DURACION_SNAP_MIN_MS = 100L;
    private static final long DURACION_SNAP_MAX_MS = 300L;
    private static final long DURACION_SNAP_LENTO_MS = 200L;

    private boolean arrastrando = false;
    private boolean animandoSnap = false;
    private int punteroActivoId = MotionEvent.INVALID_POINTER_ID;
    private float desplazamientoX = 0f;
    private List<Tecla> barraAlterna = null;
    private int paginaAlterna = 1;
    private ValueAnimator snapAnimator = null;

    private final Context contexto;
    private final EstadoTeclado estado;
    private final Runnable alSolicitarRedibujo;

    public ControladorBarraAlterna(Context contexto, EstadoTeclado estado,
                                   Runnable alSolicitarRedibujo) {
        this.contexto = contexto;
        this.estado = estado;
        this.alSolicitarRedibujo = alSolicitarRedibujo;
    }

    public boolean isArrastrando() { return arrastrando; }
    public boolean isAnimando() { return animandoSnap; }
    public int getPunteroActivoId() { return punteroActivoId; }

    public void iniciarArrastre(int pointerId, int anchoPantalla, int altoFila) {
        cancelarAnimacion();
        this.arrastrando = true;
        this.punteroActivoId = pointerId;
        this.desplazamientoX = 0f;
        cargarBarraAlterna(anchoPantalla, altoFila);
    }

    public void actualizarArrastre(float dx) {
        if (!arrastrando) return;
        desplazamientoX = dx;
        alSolicitarRedibujo.run();
    }

    public void soltarArrastre(float ancho, float velocidadX) {
        if (!arrastrando) return;
        arrastrando = false;
        punteroActivoId = MotionEvent.INVALID_POINTER_ID;
        animarSnapBarra(ancho, velocidadX);
    }

    public void cancelar() {
        cancelarAnimacion();
        boolean requeriaRedibujo = arrastrando || animandoSnap || desplazamientoX != 0f;
        arrastrando = false;
        animandoSnap = false;
        punteroActivoId = MotionEvent.INVALID_POINTER_ID;
        desplazamientoX = 0f;
        barraAlterna = null;
        if (requeriaRedibujo) {
            alSolicitarRedibujo.run();
        }
    }

    private void cancelarAnimacion() {
        if (snapAnimator != null) {
            snapAnimator.removeAllListeners();
            snapAnimator.cancel();
            snapAnimator = null;
        }
        animandoSnap = false;
    }

    public void dibujar(Canvas lienzo, List<Tecla> filaPrincipal, DibujanteTecla dibujante, int offsetY, int ancho) {
        lienzo.save();
        lienzo.translate(desplazamientoX, 0);

        for (Tecla tecla : filaPrincipal) {
            dibujante.dibujarConOffset(lienzo, tecla, estado, false, DireccionGesto.CENTRO, offsetY);
        }
        lienzo.restore();

        if (barraAlterna != null) {
            lienzo.save();
            float offsetAlterno = (desplazamientoX > 0) ? desplazamientoX - ancho : desplazamientoX + ancho;
            lienzo.translate(offsetAlterno, 0);
            for (Tecla tecla : barraAlterna) {
                dibujante.dibujarConOffset(lienzo, tecla, estado, false, DireccionGesto.CENTRO, offsetY);
            }
            lienzo.restore();
        }
    }

    private void cargarBarraAlterna(int anchoPantalla, int altoFila) {
        int paginaActual = estado.obtenerPaginaBarra();
        paginaAlterna = (paginaActual == 1) ? 2 : 1;
        String nombreXml = "barra_universal_" + paginaAlterna;

        List<List<Tecla>> filas = LectorXML.parsear(contexto, nombreXml);
        if (!filas.isEmpty()) {
            barraAlterna = filas.get(0);
            com.ncy.utilidades.DistribuidorFilas.distribuir(barraAlterna, anchoPantalla, 0, altoFila);
            for (Tecla t : barraAlterna) {
                t.setEstiloTransparente(true);
            }
        }
    }

    private void animarSnapBarra(float ancho, float velocidadX) {
        float destinoX = 0f;
        boolean cambiarPagina = false;

        float umbralDistanciaCambio = ancho / FACTOR_UMBRAL_DISTANCIA;

        if (Math.abs(velocidadX) > VELOCIDAD_FLING_PX_S) {
            if (velocidadX > 0 && desplazamientoX > -ancho / 2f) {
                destinoX = ancho;
                cambiarPagina = true;
            } else if (velocidadX < 0 && desplazamientoX < ancho / 2f) {
                destinoX = -ancho;
                cambiarPagina = true;
            }
        } else {
            if (desplazamientoX > umbralDistanciaCambio) {
                destinoX = ancho;
                cambiarPagina = true;
            } else if (desplazamientoX < -umbralDistanciaCambio) {
                destinoX = -ancho;
                cambiarPagina = true;
            }
        }

        long duracion;
        if (Math.abs(velocidadX) > VELOCIDAD_LENTA_PX_S) {
            float distanciaRestante = Math.abs(destinoX - desplazamientoX);
            duracion = (long) (distanciaRestante / Math.abs(velocidadX) * 1000);
            duracion = Math.max(DURACION_SNAP_MIN_MS, Math.min(duracion, DURACION_SNAP_MAX_MS));
        } else {
            duracion = DURACION_SNAP_LENTO_MS;
        }

        animandoSnap = true;
        snapAnimator = ValueAnimator.ofFloat(desplazamientoX, destinoX);
        snapAnimator.setDuration(duracion);
        snapAnimator.setInterpolator(new DecelerateInterpolator(2f));
        final boolean finalCambiarPagina = cambiarPagina;
        snapAnimator.addUpdateListener(anim -> {
            desplazamientoX = (float) anim.getAnimatedValue();
            alSolicitarRedibujo.run();
        });

        snapAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                animandoSnap = false;
                snapAnimator = null;
                if (finalCambiarPagina) {
                    estado.establecerPaginaBarra(paginaAlterna);
                }
                desplazamientoX = 0f;
                barraAlterna = null;
                alSolicitarRedibujo.run();
            }
        });
        snapAnimator.start();
    }
}