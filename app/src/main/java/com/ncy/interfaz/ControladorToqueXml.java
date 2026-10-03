package com.ncy.interfaz;

import android.content.Context;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.VelocityTracker;

import com.ncy.estado.EstadoTeclado;
import com.ncy.estado.ModoTeclado;
import com.ncy.manejadores.ManejadorEntrada;
import com.ncy.manejadores.ManejadorRepeticion;
import com.ncy.modelo.Tecla;
import com.ncy.teclado.LayoutTeclado;
import com.ncy.utilidades.Constantes;
import com.ncy.utilidades.DetectorGestos;
import com.ncy.utilidades.GestorTema;

import java.util.List;

public class ControladorToqueXml {

    private final VistaTeclasXml vista;
    private final ManejadorEntrada manejador;
    private final EstadoTeclado estado;
    private final LayoutTeclado layout;
    private final ControladorBarraAlterna controladorBarra;
    private final GestorTema gestorTema;
    private final int filaDesde;
    private final int filaHasta;

    private final DetectorGestos detectorGestos;
    private final DetectorToque detectorToque;
    private final ManejadorRepeticion manejadorRepeticion;

    // LA SOLUCIÓN MULTITOUCH: Un mapa de rastreadores para cada dedo activo
    private final SparseArray<RastreadorPuntero> rastreadores = new SparseArray<>();
    private VelocityTracker velocityTracker;

    public ControladorToqueXml(Context contexto, VistaTeclasXml vista, ManejadorEntrada manejador,
                               EstadoTeclado estado, LayoutTeclado layout,
                               ControladorBarraAlterna controladorBarra,
                               int filaDesde, int filaHasta, GestorTema gestorTema) {
        this.vista = vista;
        this.manejador = manejador;
        this.estado = estado;
        this.layout = layout;
        this.controladorBarra = controladorBarra;
        this.filaDesde = filaDesde;
        this.filaHasta = filaHasta;
        this.gestorTema = gestorTema;

        this.detectorGestos = new DetectorGestos(contexto);
        this.detectorToque = new DetectorToque();

        this.manejadorRepeticion = new ManejadorRepeticion(manejador);
        this.manejadorRepeticion.setListenerToqueLargo((tecla, indiceGesto) -> {
            if (tecla.obtenerCodigo() == Constantes.CODIGO_SHIFT) {
                manejador.procesarToqueLargoShift();
                vista.invalidate();
                return true;
            }
            return false;
        });
    }

    // --- NUEVOS MÉTODOS PARA PERMITIR DIBUJADO MULTITOUCH EN LA VISTA ---
    public boolean isTeclaPresionada(Tecla tecla) {
        for (int i = 0; i < rastreadores.size(); i++) {
            if (rastreadores.valueAt(i).teclaPresionada == tecla) return true;
        }
        return false;
    }

    public int getGestoEnProgreso(Tecla tecla) {
        for (int i = 0; i < rastreadores.size(); i++) {
            RastreadorPuntero r = rastreadores.valueAt(i);
            if (r.teclaPresionada == tecla) return r.gestoEnProgreso;
        }
        return 0;
    }
    // ---------------------------------------------------------------------

    public void liberarRecursos() {
        if (manejadorRepeticion != null) manejadorRepeticion.detener();
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
        rastreadores.clear();
    }

    public boolean procesarToque(MotionEvent evento) {
        if (controladorBarra.isAnimando()) return true;

        int accion = evento.getActionMasked();
        int actionIndex = evento.getActionIndex();
        int pointerId = evento.getPointerId(actionIndex);

        if (accion == MotionEvent.ACTION_DOWN) {
            if (velocityTracker != null) {
                velocityTracker.clear();
            } else {
                velocityTracker = VelocityTracker.obtain();
            }
        }
        
        if (velocityTracker != null) {
            velocityTracker.addMovement(evento);
        }

        switch (accion) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                float xActual = evento.getX(actionIndex);
                float yActual = evento.getY(actionIndex) + vista.calcularOffsetY();
                
                // Nace un nuevo dedo
                RastreadorPuntero rastreador = new RastreadorPuntero(vista.getContext());
                rastreadores.put(pointerId, rastreador);
                rastreador.procesarActionDown(xActual, yActual);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                int pointerCount = evento.getPointerCount();
                // Notificamos el movimiento a todos los dedos activos
                for (int i = 0; i < pointerCount; i++) {
                    int id = evento.getPointerId(i);
                    float xActual = evento.getX(i);
                    float yActual = evento.getY(i) + vista.calcularOffsetY();
                    
                    RastreadorPuntero rastreador = rastreadores.get(id);
                    if (rastreador != null) {
                        rastreador.procesarActionMove(xActual, yActual);
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL: {
                float velX = 0;
                if (velocityTracker != null) {
                    velocityTracker.computeCurrentVelocity(1000);
                    velX = velocityTracker.getXVelocity(pointerId); // Velocidad exclusiva de este dedo
                }
                
                // El dedo se levanta y muere el rastreador
                RastreadorPuntero rastreador = rastreadores.get(pointerId);
                if (rastreador != null) {
                    rastreador.procesarActionUp(velX);
                    rastreadores.remove(pointerId); 
                }

                if (accion == MotionEvent.ACTION_UP || accion == MotionEvent.ACTION_CANCEL) {
                    if (velocityTracker != null) {
                        velocityTracker.recycle();
                        velocityTracker = null;
                    }
                }
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // CLASE INTERNA: ESTADO INDIVIDUAL POR CADA DEDO
    // =========================================================================
    private class RastreadorPuntero {
        private float xInicial;
        private float yInicial;
        private Tecla teclaPresionada;
        private boolean gestoEjecutado;
        private int gestoEnProgreso = 0;
        private final MotorSlider motorSlider; // Un motor independiente por dedo

        public RastreadorPuntero(Context contexto) {
            this.motorSlider = new MotorSlider(contexto, (tecla, indiceGesto) -> {
                manejadorRepeticion.detener();
                manejador.procesarToque(tecla, indiceGesto);
            });
        }

        public void procesarActionDown(float xActual, float yActual) {
            xInicial = xActual;
            yInicial = yActual;
            gestoEnProgreso = 0;
            gestoEjecutado = false;
            motorSlider.reiniciar(xActual, yActual);

            List<List<Tecla>> todas = layout.obtenerMatriz();
            int[] rango = layout.calcularRangoFilas(filaDesde, filaHasta);
            List<List<Tecla>> filasRango = todas.subList(rango[0], rango[1]);

            teclaPresionada = detectorToque.encontrar(xActual, yActual, filasRango);

            if (teclaPresionada != null) {
                manejadorRepeticion.iniciar(teclaPresionada, 0);
                vista.invalidate();
            }
        }

        public void procesarActionMove(float xActual, float yActual) {
            if (teclaPresionada == null) return;

            if (!gestoEjecutado && !controladorBarra.isArrastrando()) {
                float dx = xActual - xInicial;
                float dy = yActual - yInicial;

                if (Math.abs(dx) > detectorGestos.getUmbralMinimoPx() && Math.abs(dx) > Math.abs(dy)) {
                    if (estado.obtenerModoActual() != ModoTeclado.PORTAPAPELES && teclaPresionada.obtenerY() == 0) {
                        manejadorRepeticion.detener();
                        
                        float densidad = vista.getContext().getResources().getDisplayMetrics().density;
                        int altoFila = Math.round(gestorTema.obtenerTemaActivo().getAlturaFilaBaseDp() * densidad);
                        
                        if (!layout.obtenerMatriz().isEmpty() && !layout.obtenerMatriz().get(0).isEmpty()) {
                            altoFila = layout.obtenerMatriz().get(0).get(0).obtenerAlto();
                        }
                        controladorBarra.iniciarArrastre(vista.getWidth(), altoFila);
                        return;
                    }
                }
            }

            if (controladorBarra.isArrastrando()) {
                controladorBarra.actualizarArrastre(xActual - xInicial);
                return;
            }

            if (motorSlider.evaluar(xActual, yActual, teclaPresionada)) {
                gestoEjecutado = true;
                vista.invalidate();
                return;
            }

            if (!motorSlider.isActivo() && !gestoEjecutado) {
                if (detectorGestos.superoUmbral(xInicial, yInicial, xActual, yActual)) {
                    int tipoGesto = detectorGestos.evaluarGesto(xInicial, yInicial, xActual, yActual);
                    if (tipoGesto != gestoEnProgreso) {
                        gestoEnProgreso = tipoGesto;
                        vista.invalidate();
                    }

                    if (tipoGesto != 0 && detectorGestos.superoUmbralConfirmacion(xInicial, yInicial, xActual, yActual)) {
                        ModoTeclado modoAntes = estado.obtenerModoActual();
                        manejadorRepeticion.detener();
                        manejador.procesarToque(teclaPresionada, tipoGesto);
                        gestoEjecutado = true;
                        gestoEnProgreso = 0;

                        if (estado.obtenerModoActual() != modoAntes) vista.notificarCambioModo();
                        else vista.invalidate();
                    }
                }
            }
        }

        public void procesarActionUp(float velocidadX) {
            if (controladorBarra.isArrastrando()) {
                controladorBarra.soltarArrastre(vista.getWidth(), velocidadX);
                return;
            }

            ModoTeclado modoAntes = estado.obtenerModoActual();
            if (teclaPresionada != null && !gestoEjecutado && !manejadorRepeticion.isYaEjecutoAlMenosUnaVez()) {
                manejador.procesarToque(teclaPresionada, 0);
            }

            manejadorRepeticion.detener();
            teclaPresionada = null;
            gestoEnProgreso = 0;

            if (estado.obtenerModoActual() != modoAntes) vista.notificarCambioModo();
            else vista.invalidate();
        }
    }
}