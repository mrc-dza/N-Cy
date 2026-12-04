package com.ncy.manejadores;
import java.util.function.Supplier;

import android.icu.text.BreakIterator;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.ncy.estado.EstadoTeclado;
import com.ncy.modelo.TeclaCaracter;
import com.ncy.utilidades.Constantes;


public class ManejadorEdicion {

    private final BreakIterator breakIterator = BreakIterator.getCharacterInstance();

    private final Supplier<InputConnection> proveedorConexion;
    private final EstadoTeclado estado;
    private final SimuladorHardware simulador;

    public ManejadorEdicion(EstadoTeclado estado, SimuladorHardware simulador, Supplier<InputConnection> proveedorConexion) {
        this.estado = estado;
        this.simulador = simulador;
        this.proveedorConexion = proveedorConexion;
    }

    public void insertarTexto(String texto) {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null || texto == null || texto.isEmpty()) return;
        conexion.commitText(texto, 1);
        limpiarModificadoresAtajo();
    }

    public void procesarCaracter(TeclaCaracter tecla) {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;

        String texto = tecla.obtenerEtiqueta();
        if (texto == null || texto.isEmpty()) return;

        boolean esAtajo = estado.isModificadorActivo(Constantes.CODIGO_CTRL)
                       || estado.isModificadorActivo(Constantes.CODIGO_ALT);

        if (esAtajo && texto.length() == 1) {
            char c = com.ncy.utilidades.Mayusculas.aplicar(texto, false).charAt(0);
            if (c >= 'a' && c <= 'z') {
                int keyCode = c - 'a' + KeyEvent.KEYCODE_A;
                int metaState = simulador.calcularMetaState();
                simulador.enviarAtajoCaracter(keyCode, metaState);
                limpiarModificadoresAtajo();
                return;
            }
        }

        // Si es un solo dígito (0-9) en un campo numérico/OTP/teléfono:
        // cerramos cualquier composición previa y enviamos tanto commitText como fallback KeyEvent si hace falta
        if (texto.length() == 1 && texto.charAt(0) >= '0' && texto.charAt(0) <= '9' && estado.isCampoNumerico()) {
            conexion.finishComposingText();
            boolean aceptado = conexion.commitText(texto, 1);
            if (!aceptado) {
                int keyCode = KeyEvent.KEYCODE_0 + (texto.charAt(0) - '0');
                simulador.enviarAtajoCaracter(keyCode, 0);
            }
            limpiarModificadoresAtajo();
            return;
        }

        if (estado.isModificadorActivo(Constantes.CODIGO_SHIFT)) {
            texto = com.ncy.utilidades.Mayusculas.aplicar(texto, true);
            estado.consumirShiftSiEsNecesario();
        } else {
            texto = com.ncy.utilidades.Mayusculas.aplicar(texto, false);
            estado.fijarShiftAutomatico(com.ncy.estado.EstadoShift.APAGADO);
        }

        conexion.commitText(texto, 1);
        limpiarModificadoresAtajo();
    }

    

    public void procesarEdicion(int codigo) {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;

        int metaStateGuardado = simulador.calcularMetaState();

        switch (codigo) {
            case Constantes.CODIGO_CURSOR_IZQUIERDA -> { simulador.enviarAtajoCaracter(android.view.KeyEvent.KEYCODE_DPAD_LEFT, metaStateGuardado); return; }
            case Constantes.CODIGO_CURSOR_DERECHA -> { simulador.enviarAtajoCaracter(android.view.KeyEvent.KEYCODE_DPAD_RIGHT, metaStateGuardado); return; }
            case Constantes.CODIGO_CURSOR_ARRIBA -> { simulador.enviarAtajoCaracter(android.view.KeyEvent.KEYCODE_DPAD_UP, metaStateGuardado); return; }
            case Constantes.CODIGO_CURSOR_ABAJO -> { simulador.enviarAtajoCaracter(android.view.KeyEvent.KEYCODE_DPAD_DOWN, metaStateGuardado); return; }
        }

        if (codigo == Constantes.CODIGO_BORRAR && estado.isModificadorActivo(Constantes.CODIGO_CTRL)) {
            borrarPalabraHaciaAtras();
            limpiarModificadoresAtajo();
            return;
        }

        switch (codigo) {
            case Constantes.CODIGO_BORRAR -> {
                CharSequence seleccion = conexion.getSelectedText(0);
                if (seleccion != null && seleccion.length() > 0) conexion.commitText("", 1);
                else borrarUnGrafema();
            }
            case Constantes.CODIGO_BORRAR_PALABRA -> borrarPalabraHaciaAtras();
            case Constantes.CODIGO_SUPRIMIR_PALABRA -> borrarPalabraHaciaAdelante();
            case Constantes.CODIGO_ENTER -> {
                if (metaStateGuardado != 0 && !estado.isModificadorActivo(Constantes.CODIGO_SHIFT)) simulador.enviarEnter(metaStateGuardado);
                else {
                    int accionIme = estado.obtenerAccionIme();
                    if (!estado.isMultilinea() && !estado.isNoEnterAction() && accionIme != EditorInfo.IME_ACTION_UNSPECIFIED && accionIme != EditorInfo.IME_ACTION_NONE) conexion.performEditorAction(accionIme);
                    else simulador.enviarEnter(metaStateGuardado);
                }
            }
            case Constantes.CODIGO_ESPACIO -> {
                if (metaStateGuardado != 0) simulador.enviarAtajoCaracter(android.view.KeyEvent.KEYCODE_SPACE, metaStateGuardado);
                else conexion.commitText(" ", 1);
            }
            case Constantes.CODIGO_TAB -> simulador.enviarAtajoCaracter(android.view.KeyEvent.KEYCODE_TAB, metaStateGuardado);
            case Constantes.CODIGO_LIMPIAR -> {
                conexion.beginBatchEdit();
                conexion.performContextMenuAction(android.R.id.selectAll);
                conexion.commitText("", 1);
                conexion.endBatchEdit();
            }
        }
        limpiarModificadoresAtajo();
    }

    private void borrarPalabraHaciaAtras() {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;
        CharSequence seleccion = conexion.getSelectedText(0);
        if (seleccion != null && seleccion.length() > 0) {
            conexion.commitText("", 1);
            return;
        }
        CharSequence texto = conexion.getTextBeforeCursor(500, 0);
        if (texto == null || texto.length() == 0) return;
        int n = 0, i = texto.length() - 1;
        while (i >= 0 && Character.isWhitespace(texto.charAt(i))) { n++; i--; }
        while (i >= 0 && !Character.isWhitespace(texto.charAt(i))) { n++; i--; }
        if (n > 0) conexion.deleteSurroundingText(n, 0);
    }

    private void borrarUnGrafema() {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;
        // K-15: Ventana pequeña (16 chars) evita cuellos de botella de IPC en cada pulso
        CharSequence antes = conexion.getTextBeforeCursor(16, 0);
        if (antes == null || antes.length() == 0) {
            conexion.deleteSurroundingText(1, 0);
            return;
        }

        String texto = antes.toString();
        int fin = texto.length();
        int inicio;

        try {
            breakIterator.setText(texto);
            inicio = breakIterator.preceding(fin);
            if (inicio == BreakIterator.DONE || inicio >= fin) {
                inicio = fin - 1;
            }
        } catch (Exception e) {
            inicio = fin - 1;
        }

        int aBorrar = fin - inicio;
        if (aBorrar < 1) aBorrar = 1;

        conexion.deleteSurroundingText(aBorrar, 0);
    }

    private void limpiarModificadoresAtajo() {
        if (estado.isModificadorActivo(Constantes.CODIGO_CTRL)) {
            estado.alternarModificador(Constantes.CODIGO_CTRL);
        }
        if (estado.isModificadorActivo(Constantes.CODIGO_ALT)) {
            estado.alternarModificador(Constantes.CODIGO_ALT);
        }
        // Añadido: Consumir Shift si se usó en el atajo (ej: Ctrl + Shift + Letra)
        if (estado.isModificadorActivo(Constantes.CODIGO_SHIFT)) {
            estado.consumirShiftSiEsNecesario();
        }
    }


    private void borrarPalabraHaciaAdelante() {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;
        CharSequence texto = conexion.getTextAfterCursor(500, 0);
        if (texto == null || texto.length() == 0) return;
        int n = 0, i = 0, len = texto.length();
        while (i < len && Character.isWhitespace(texto.charAt(i))) { n++; i++; }
        while (i < len && !Character.isWhitespace(texto.charAt(i))) { n++; i++; }
        if (n > 0) conexion.deleteSurroundingText(0, n);
    }
}