package com.ncy.servicio;

import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.ncy.estado.EstadoShift;
import com.ncy.estado.EstadoTeclado;
import com.ncy.estado.ModoTeclado;
import com.ncy.interfaz.VistaTeclado;
import com.ncy.utilidades.ContenedorNcy;
import com.ncy.utilidades.GestorTema;

public class ServicioTeclado extends InputMethodService {

    private VistaTeclado vistaTeclado;
    private ContenedorNcy contenedor;

    private final Runnable oyenteConfiguracion = () -> {
        contenedor.obtenerGestorTema().recargarDesdePreferencias();
        if (vistaTeclado != null) {
            vistaTeclado.reconstruirYRedibujar();
            updateInputViewShown();
        }
    };

    private final GestorTema.OnTemaCambiadoListener oyenteTema = nuevoTema -> {
        if (vistaTeclado != null) {
            vistaTeclado.aplicarTema(nuevoTema);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        this.contenedor = new ContenedorNcy(this);
        contenedor.obtenerRepositorioConfig().setOyenteCambiosVisuales(oyenteConfiguracion);
        contenedor.obtenerGestorTema().agregarOyente(oyenteTema);
    }

    @Override
    public View onCreateInputView() {
        this.vistaTeclado = new VistaTeclado(
            this,
            contenedor.obtenerManejadorEntrada(),
            contenedor.obtenerEstadoTeclado(),
            contenedor.obtenerManejadorPortapapeles(),
            contenedor.obtenerGestorEmojisRecientes(),
            contenedor.obtenerGestorTema(),
            contenedor.obtenerRepositorioConfig()
        );
        return vistaTeclado;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        EstadoTeclado estado = contenedor.obtenerEstadoTeclado();
        estado.configurarContextoEntrada(info.imeOptions, info.inputType);

        if (!restarting) {
            estado.limpiarModificadores();
        }

        if (estado.isCampoNumerico()) {
            estado.establecerModo(ModoTeclado.NUMEROS);
        } else if (!restarting) {
            estado.establecerModo(ModoTeclado.LETRAS);
        } else if (estado.obtenerModoActual() == ModoTeclado.NUMEROS) {
            estado.establecerModo(ModoTeclado.LETRAS);
        }

        actualizarMayusculasAutomaticas();
        if (vistaTeclado != null) vistaTeclado.reconstruirYRedibujar();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        super.onFinishInputView(finishingInput);
        if (contenedor != null) contenedor.obtenerManejadorEntrada().onFinishInput();
        if (vistaTeclado != null) vistaTeclado.alOcultar();
    }

    // CORRECCIÓN DE OVERLAP (Empujar apps hacia arriba)
    @Override
    public void onComputeInsets(Insets outInsets) {
        super.onComputeInsets(outInsets);
        if (!isExtractViewShown()) {
            outInsets.contentTopInsets = outInsets.visibleTopInsets;
        }
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (contenedor != null) {
            contenedor.obtenerGestorTema().removerOyente(oyenteTema);
            contenedor.obtenerRepositorioConfig().setOyenteCambiosVisuales(null);
            contenedor.destruir();
        }
    }

    @Override
    public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd, int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
        actualizarMayusculasAutomaticas();
    }

    private void actualizarMayusculasAutomaticas() {
        if (contenedor == null) return;

        EstadoTeclado estado = contenedor.obtenerEstadoTeclado();

        if (estado == null) return;
        if (estado.obtenerModoActual() != ModoTeclado.LETRAS) return;
        if (estado.obtenerEstadoShift() == EstadoShift.BLOQUEADO) return;
        if (estado.isShiftManual()) return;

        if (!contenedor.obtenerRepositorioConfig().leerAutoMayusculas() || estado.bloquearAutoMayusculasPorTipo()) {
            EstadoShift estadoAnterior = estado.obtenerEstadoShift();
            estado.fijarShiftAutomatico(EstadoShift.APAGADO);
            if (estadoAnterior != EstadoShift.APAGADO && vistaTeclado != null) {
                vistaTeclado.redibujar();
            }
            return;
        }

        InputConnection conexion = getCurrentInputConnection();
        EditorInfo editorInfo = getCurrentInputEditorInfo();

        if (conexion == null || editorInfo == null) return;

        int inputType = editorInfo.inputType;
        int clase = inputType & InputType.TYPE_MASK_CLASS;
        EstadoShift estadoNuevo = EstadoShift.APAGADO;

        if (clase == InputType.TYPE_CLASS_TEXT) {
            int flagsMayusculas = inputType & (InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS |
                                               InputType.TYPE_TEXT_FLAG_CAP_WORDS |
                                               InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);

            if (flagsMayusculas != 0) {
                int modoMayusculas = conexion.getCursorCapsMode(inputType);
                if (modoMayusculas != 0) {
                    estadoNuevo = EstadoShift.NORMAL;
                }
            }
        }

        EstadoShift estadoAnterior = estado.obtenerEstadoShift();
        if (estadoAnterior != estadoNuevo) {
            estado.fijarShiftAutomatico(estadoNuevo);
            if (vistaTeclado != null) {
                vistaTeclado.redibujar();
            }
        }
    }
}