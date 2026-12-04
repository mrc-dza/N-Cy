package com.ncy.manejadores;

import android.os.Handler;
import android.os.Looper;
import com.ncy.modelo.Tecla;
import com.ncy.utilidades.Constantes;
import com.ncy.modelo.DireccionGesto;

public class ManejadorRepeticion {

    public interface ListenerToqueLargo {
        boolean onToqueLargo(Tecla tecla, DireccionGesto direccionGesto);
    }

    private final Handler temporizador;
    private final ManejadorEntrada manejadorEntrada;
    private ListenerToqueLargo listenerToqueLargo;

    private Tecla teclaActual;
    private DireccionGesto indiceGestoActual;
    private boolean yaEjecutoAlMenosUnaVez;

    // === CONFIGURACIÓN DE VELOCIDAD FLUIDA ===
    private int contadorRepeticiones;
    
    private static final int RETRASO_INICIAL  = 400; // Espera inicial antes de repetir (ms)
    private static final int INTERVALO_NORMAL = 40;  // Velocidad de inicio (ms)
    private static final int INTERVALO_RAPIDO = 10;  // Velocidad tope máxima (ms)
    
    // Transición suave (Curva de aceleración)
    private static final int UMBRAL_INICIO_ACELERACION = 8;  // Empieza a acelerar tras 8 letras
    private static final int UMBRAL_MAXIMA_VELOCIDAD   = 35; // Alcanza la velocidad tope a las 35 letras

    private final Runnable tareaToqueLargo = this::ejecutarToqueLargo;
    private final Runnable tareaRepeticion = this::ejecutarRepeticion;

    public ManejadorRepeticion(ManejadorEntrada manejadorEntrada) {
        this.temporizador = new Handler(Looper.getMainLooper());
        this.manejadorEntrada = manejadorEntrada;
    }

    public void setListenerToqueLargo(ListenerToqueLargo listener) {
        this.listenerToqueLargo = listener;
    }

    public void iniciar(Tecla tecla, DireccionGesto direccionGesto) {
        detener();
        this.teclaActual = tecla;
        this.indiceGestoActual = direccionGesto;
        this.yaEjecutoAlMenosUnaVez = false;
        this.contadorRepeticiones = 0;

        temporizador.postDelayed(tareaToqueLargo, RETRASO_INICIAL);
    }

    public void detener() {
        temporizador.removeCallbacks(tareaToqueLargo);
        temporizador.removeCallbacks(tareaRepeticion);
        this.teclaActual = null;
    }

    public boolean isYaEjecutoAlMenosUnaVez() {
        return yaEjecutoAlMenosUnaVez;
    }

    private void ejecutarToqueLargo() {
        boolean consumido = false;
        if (teclaActual != null && listenerToqueLargo != null) {
            consumido = listenerToqueLargo.onToqueLargo(teclaActual, indiceGestoActual);
        }
        if (consumido) {
            yaEjecutoAlMenosUnaVez = true; 
            return;
        }
        if (teclaActual != null) {
            // Obtenemos la tecla exacta hacia la que deslizó el dedo
            Tecla teclaDestino = teclaActual.obtenerGesto(indiceGestoActual);
            
            if (teclaDestino.isRepetible()) {
                temporizador.postDelayed(tareaRepeticion, INTERVALO_NORMAL);
            }
        }
    }

    private void ejecutarRepeticion() {
        if (teclaActual != null) {
            contadorRepeticiones++;
            int intervaloActual = INTERVALO_NORMAL;

            // Obtenemos la tecla exacta para saber si debemos acelerar (ej. botón borrar)
            Tecla teclaDestino = teclaActual.obtenerGesto(indiceGestoActual);

            if (teclaDestino.obtenerCodigo() == Constantes.CODIGO_BORRAR) {
                if (contadorRepeticiones >= UMBRAL_MAXIMA_VELOCIDAD) {
                    intervaloActual = INTERVALO_RAPIDO; // Velocidad tope
                } else if (contadorRepeticiones > UMBRAL_INICIO_ACELERACION) {
                    // Cálculo matemático para transición suave (Interpolación Lineal)
                    float progreso = (float) (contadorRepeticiones - UMBRAL_INICIO_ACELERACION) / 
                                     (UMBRAL_MAXIMA_VELOCIDAD - UMBRAL_INICIO_ACELERACION);
                    intervaloActual = (int) (INTERVALO_NORMAL - ((INTERVALO_NORMAL - INTERVALO_RAPIDO) * progreso));
                }
            }

            manejadorEntrada.procesarToque(teclaActual, indiceGestoActual);
            yaEjecutoAlMenosUnaVez = true;
            temporizador.postDelayed(tareaRepeticion, intervaloActual);
        }
    }


   
}