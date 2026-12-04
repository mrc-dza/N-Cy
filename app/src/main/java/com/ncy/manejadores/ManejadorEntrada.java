package com.ncy.manejadores;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.inputmethod.InputConnection;
import java.util.function.Supplier;

import com.ncy.datos.RepositorioConfiguracion;
import com.ncy.estado.EstadoShift;
import com.ncy.estado.EstadoTeclado;
import com.ncy.modelo.*;
import com.ncy.utilidades.Constantes;

public class ManejadorEntrada {

    private final EstadoTeclado estado;
    private final ManejadorModos modos;
    private final ManejadorPortapapeles portapapeles;
    private final SimuladorHardware simulador;
    private final ManejadorEdicion edicion;
    private final InputMethodService servicioIme;
    private final RepositorioConfiguracion repositorioConfig;
    private final Vibrator vibrador;

    private long tiempoUltimoShift = 0;
    private static final int UMBRAL_DOBLE_TOQUE = 400;


    public ManejadorEntrada(InputMethodService servicioIme,
                            EstadoTeclado estado,
                            ManejadorPortapapeles portapapeles,
                            RepositorioConfiguracion repositorioConfig,
                            Supplier<InputConnection> proveedorConexion) {
        this.servicioIme  = servicioIme;
        this.estado       = estado;
        this.portapapeles = portapapeles;
        this.repositorioConfig = repositorioConfig;
        this.vibrador     = (Vibrator) servicioIme.getSystemService(Context.VIBRATOR_SERVICE); 
        this.simulador    = new SimuladorHardware(estado, proveedorConexion);
        this.edicion      = new ManejadorEdicion(estado, simulador, proveedorConexion);
        this.modos        = new ManejadorModos(estado, servicioIme);
    }

    public void procesarToque(Tecla teclaRaiz, DireccionGesto direccionGesto) {
        Tecla teclaFinal = teclaRaiz.obtenerGesto(direccionGesto);

        if (teclaFinal instanceof TeclaCaracter tc) {
            edicion.procesarCaracter(tc);
        } else if (teclaFinal instanceof TeclaModificador tm) {
            procesarModificador(tm);
        } else if (teclaFinal instanceof TeclaAccion ta) {
            procesarAccion(ta);
        }

        // LIMPIEZA MAESTRA CENTRALIZADA: 
        if (!(teclaFinal instanceof TeclaModificador)) {
            int codigo = teclaFinal.obtenerCodigo();
            
            // Detectamos si es una tecla de movimiento o selección
            boolean esNavegacion = (
                codigo == Constantes.CODIGO_CURSOR_IZQUIERDA || codigo == Constantes.CODIGO_CURSOR_DERECHA || 
                codigo == Constantes.CODIGO_CURSOR_ARRIBA    || codigo == Constantes.CODIGO_CURSOR_ABAJO ||
                codigo == Constantes.CODIGO_FLECHA_IZQUIERDA || codigo == Constantes.CODIGO_FLECHA_DERECHA || 
                codigo == Constantes.CODIGO_FLECHA_ARRIBA    || codigo == Constantes.CODIGO_FLECHA_ABAJO ||
                codigo == Constantes.CODIGO_HOME             || codigo == Constantes.CODIGO_END ||
                codigo == Constantes.CODIGO_REPAG            || codigo == Constantes.CODIGO_AVPAG
            );

            if (estado.isModificadorActivo(Constantes.CODIGO_CTRL)) estado.alternarModificador(Constantes.CODIGO_CTRL);
            if (estado.isModificadorActivo(Constantes.CODIGO_ALT)) estado.alternarModificador(Constantes.CODIGO_ALT);
            
            // Excepción clave: Si es una flecha, NO consumimos el Shift.
            // Esto permite mantener el Shift en estado NORMAL mientras sombreas texto.
            if (estado.isModificadorActivo(Constantes.CODIGO_SHIFT) && !esNavegacion) {
                estado.consumirShiftSiEsNecesario();
            }
        }

        simulador.actualizarEstadoModificadores();
    }


    private void evaluarToqueShift() {
        long ahora = System.currentTimeMillis();
        if (estado.obtenerEstadoShift() == EstadoShift.NORMAL && (ahora - tiempoUltimoShift < UMBRAL_DOBLE_TOQUE)) {
            estado.fijarEstadoShift(EstadoShift.BLOQUEADO);
            tiempoUltimoShift = 0; 
        } else {
            EstadoShift nuevoEstado = (estado.obtenerEstadoShift() == EstadoShift.APAGADO) ? EstadoShift.NORMAL : EstadoShift.APAGADO;
            estado.fijarEstadoShift(nuevoEstado);
            tiempoUltimoShift = (nuevoEstado == EstadoShift.APAGADO) ? 0 : ahora;
        }
    }





    public void insertarEmoji(String emoji) {
        ejecutarVibracion();
        edicion.insertarTexto(emoji);
    }

    public void borrarAtras() {
        edicion.procesarEdicion(Constantes.CODIGO_BORRAR);
    }

    public void ejecutarVibracion() {
        if (vibrador != null && repositorioConfig != null && repositorioConfig.leerVibracion()) {
            vibrador.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
        }
    }


    public void procesarToqueLargoShift() {
        estado.fijarEstadoShift(EstadoShift.BLOQUEADO);
        simulador.actualizarEstadoModificadores();
    }

    public void onFinishInput() {
        simulador.soltarTodo();
        estado.limpiarModificadores();
    }

    private void procesarModificador(TeclaModificador tecla) {
        int codigo = tecla.obtenerCodigo();
        if (codigo == Constantes.CODIGO_SHIFT) {
            evaluarToqueShift();
        } else {
            estado.alternarModificador(codigo);
        }
    }


    private void procesarAccion(TeclaAccion accionBoton) {
        int codigo = accionBoton.obtenerCodigo();
        
        if (codigo == Constantes.CODIGO_CAMBIAR_BARRA) {
            cambiarPaginaBarra();
            return;
        }

        AccionTecla accion = AccionTecla.porCodigo(codigo);
        
        switch (accion.getHandler()) {
            case EDICION -> edicion.procesarEdicion(codigo);
            case HARDWARE -> simulador.procesarTeclaHardware(codigo);
            case PORTAPAPELES -> portapapeles.procesarAccion(codigo);
            case MODOS -> modos.procesarAccion(codigo);
            case NINGUNO -> {
                if (codigo >= Constantes.CODIGO_F12 && codigo <= Constantes.CODIGO_F1) {
                    simulador.procesarTeclaHardware(codigo);
                }
            }
        }
    }

    private void cambiarPaginaBarra() {
        estado.alternarPaginaBarra();
    }
}