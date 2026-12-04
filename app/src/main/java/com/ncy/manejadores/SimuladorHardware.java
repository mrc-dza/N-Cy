package com.ncy.manejadores;

import android.os.SystemClock;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.InputConnection;

import com.ncy.estado.EstadoTeclado;
import com.ncy.utilidades.Constantes;

import java.util.function.Supplier;

public class SimuladorHardware {

    private final Supplier<InputConnection> proveedorConexion;
    private final EstadoTeclado estado;

    // Memoria para sostener las teclas físicas con su propio downTime real
    private boolean shiftPresionado = false;
    private boolean ctrlPresionado = false;
    private boolean altPresionado = false;

    private long downTimeShift = 0;
    private long downTimeCtrl = 0;
    private long downTimeAlt = 0;

    public SimuladorHardware(EstadoTeclado estado, Supplier<InputConnection> proveedorConexion) {
        this.estado = estado;
        this.proveedorConexion = proveedorConexion;
    }

    public void actualizarEstadoModificadores() {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;

        long ahora = SystemClock.uptimeMillis();
        int meta = calcularMetaState();

        boolean requiereShift = estado.isModificadorActivo(Constantes.CODIGO_SHIFT);
        boolean requiereCtrl  = estado.isModificadorActivo(Constantes.CODIGO_CTRL);
        boolean requiereAlt   = estado.isModificadorActivo(Constantes.CODIGO_ALT);

        if (requiereShift && !shiftPresionado) {
            downTimeShift = ahora;
            enviarEventoConTiempo(downTimeShift, ahora, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, meta);
            shiftPresionado = true;
        } else if (!requiereShift && shiftPresionado) {
            enviarEventoConTiempo(downTimeShift, ahora, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, meta);
            shiftPresionado = false;
            downTimeShift = 0;
        }

        if (requiereCtrl && !ctrlPresionado) {
            downTimeCtrl = ahora;
            enviarEventoConTiempo(downTimeCtrl, ahora, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_CTRL_LEFT, meta);
            ctrlPresionado = true;
        } else if (!requiereCtrl && ctrlPresionado) {
            enviarEventoConTiempo(downTimeCtrl, ahora, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_CTRL_LEFT, meta);
            ctrlPresionado = false;
            downTimeCtrl = 0;
        }

        if (requiereAlt && !altPresionado) {
            downTimeAlt = ahora;
            enviarEventoConTiempo(downTimeAlt, ahora, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ALT_LEFT, meta);
            altPresionado = true;
        } else if (!requiereAlt && altPresionado) {
            enviarEventoConTiempo(downTimeAlt, ahora, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ALT_LEFT, meta);
            altPresionado = false;
            downTimeAlt = 0;
        }
    }

    public void soltarTodo() {
        long ahora = SystemClock.uptimeMillis();
        if (shiftPresionado) enviarEventoConTiempo(downTimeShift, ahora, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, 0);
        if (ctrlPresionado)  enviarEventoConTiempo(downTimeCtrl, ahora, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_CTRL_LEFT, 0);
        if (altPresionado)   enviarEventoConTiempo(downTimeAlt, ahora, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ALT_LEFT, 0);
        shiftPresionado = false;
        ctrlPresionado = false;
        altPresionado = false;
        downTimeShift = 0;
        downTimeCtrl = 0;
        downTimeAlt = 0;
    }

    public void procesarTeclaHardware(int codigo) {
        actualizarEstadoModificadores();

        int metaState = calcularMetaState();
        switch (codigo) {
            case Constantes.CODIGO_FLECHA_ARRIBA, Constantes.CODIGO_CURSOR_ARRIBA -> enviar(KeyEvent.KEYCODE_DPAD_UP, metaState);
            case Constantes.CODIGO_FLECHA_ABAJO, Constantes.CODIGO_CURSOR_ABAJO -> enviar(KeyEvent.KEYCODE_DPAD_DOWN, metaState);
            case Constantes.CODIGO_FLECHA_IZQUIERDA, Constantes.CODIGO_CURSOR_IZQUIERDA -> enviar(KeyEvent.KEYCODE_DPAD_LEFT, metaState);
            case Constantes.CODIGO_FLECHA_DERECHA, Constantes.CODIGO_CURSOR_DERECHA -> enviar(KeyEvent.KEYCODE_DPAD_RIGHT, metaState);
            case Constantes.CODIGO_REPAG -> enviar(KeyEvent.KEYCODE_PAGE_UP, metaState);
            case Constantes.CODIGO_AVPAG -> enviar(KeyEvent.KEYCODE_PAGE_DOWN, metaState);
            case Constantes.CODIGO_HOME -> enviar(KeyEvent.KEYCODE_MOVE_HOME, metaState);
            case Constantes.CODIGO_END -> enviar(KeyEvent.KEYCODE_MOVE_END, metaState);
            case Constantes.CODIGO_SUPRIMIR -> enviar(KeyEvent.KEYCODE_FORWARD_DEL, metaState);
            case Constantes.CODIGO_INSERT -> enviar(KeyEvent.KEYCODE_INSERT, metaState);
            case Constantes.CODIGO_SCROLL_LOCK -> enviar(KeyEvent.KEYCODE_SCROLL_LOCK, metaState);
            case Constantes.CODIGO_UNDO -> enviar(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON);
            case Constantes.CODIGO_REDO -> enviar(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON | KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON);
            case Constantes.CODIGO_ESC -> procesarEsc(metaState);
            default -> {
                if (codigo >= Constantes.CODIGO_F12 && codigo <= Constantes.CODIGO_F1) {
                    int offset = Constantes.CODIGO_F1 - codigo;
                    enviar(KeyEvent.KEYCODE_F1 + offset, metaState);
                }
            }
        }
    }

    public void enviarAtajoCaracter(int keyCode, int metaState) {
        actualizarEstadoModificadores();
        enviar(keyCode, metaState);
    }

    public void enviarEnter(int metaState) {
        actualizarEstadoModificadores();
        enviar(KeyEvent.KEYCODE_ENTER, metaState);
    }

    public int calcularMetaState() {
        int metaState = 0;
        if (estado.isModificadorActivo(Constantes.CODIGO_SHIFT)) {
            metaState |= KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON;
        }
        if (estado.isModificadorActivo(Constantes.CODIGO_CTRL)) {
            metaState |= KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON;
        }
        if (estado.isModificadorActivo(Constantes.CODIGO_ALT)) {
            metaState |= KeyEvent.META_ALT_ON | KeyEvent.META_ALT_LEFT_ON;
        }
        return metaState;
    }

    private void procesarEsc(int metaState) {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;
        CharSequence seleccion = conexion.getSelectedText(0);
        if (seleccion != null && seleccion.length() > 0) {
            estado.limpiarModificadores();
            actualizarEstadoModificadores();
            enviar(KeyEvent.KEYCODE_DPAD_RIGHT, 0);
        } else {
            enviar(KeyEvent.KEYCODE_ESCAPE, metaState);
        }
    }

    private void enviar(int keyCode, int metaState) {
        long ahora = SystemClock.uptimeMillis();
        enviarEventoConTiempo(ahora, ahora, KeyEvent.ACTION_DOWN, keyCode, metaState);
        enviarEventoConTiempo(ahora, ahora, KeyEvent.ACTION_UP, keyCode, metaState);
    }

    private void enviarEventoConTiempo(long downTime, long eventTime, int action, int keyCode, int metaState) {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;
        long dTime = (downTime > 0) ? downTime : eventTime;

        conexion.sendKeyEvent(new KeyEvent(
                dTime, eventTime, action, keyCode, 0, metaState,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0,
                KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE));
    }
}