package com.ncy.estado;

import android.text.InputType;
import android.util.SparseBooleanArray;
import android.view.inputmethod.EditorInfo;
import com.ncy.utilidades.Constantes;

public class EstadoTeclado {

    private ModoTeclado modoActual  = ModoTeclado.LETRAS;
    private EstadoShift estadoShift = EstadoShift.APAGADO;
    private boolean shiftEsManual   = false;
    private final SparseBooleanArray modificadoresActivos = new SparseBooleanArray();

    private int imeOptions;
    private int inputType;
    private int paginaBarraActiva = 1;
    private Runnable onEstadoCambiadoListener;

    public void setOnEstadoCambiadoListener(Runnable listener) {
        this.onEstadoCambiadoListener = listener;
    }

    private void notificarCambio() {
        if (onEstadoCambiadoListener != null) onEstadoCambiadoListener.run();
    }

    public int obtenerPaginaBarra() {
        return paginaBarraActiva;
    }

    public void alternarPaginaBarra() {
        paginaBarraActiva = (paginaBarraActiva == 1) ? 2 : 1;
        notificarCambio();
    }

    public void establecerPaginaBarra(int pagina) {
        this.paginaBarraActiva = pagina;
        notificarCambio();
    }

    public void establecerModo(ModoTeclado modo) {
        if (this.modoActual != modo) {
            this.modoActual = modo;
            limpiarModificadores();
            notificarCambio();
        }
    }

    public void configurarContextoEntrada(int imeOptions, int inputType) {
        this.imeOptions = imeOptions;
        this.inputType  = inputType;
    }

    public int obtenerInputType() {
        return inputType;
    }

    /**
     * Campos numéricos reales (números, PIN numérico, teléfono, fecha/hora)
     * que deben abrir directamente en ModoTeclado.NUMEROS.
     */
    public boolean isCampoNumerico() {
        int clase = inputType & InputType.TYPE_MASK_CLASS;
        return clase == InputType.TYPE_CLASS_NUMBER
                || clase == InputType.TYPE_CLASS_PHONE
                || clase == InputType.TYPE_CLASS_DATETIME;
    }

    /**
     * PIN exclusivamente numérico (TYPE_CLASS_NUMBER + TYPE_NUMBER_VARIATION_PASSWORD).
     */
    public boolean isPinNumerico() {
        int clase = inputType & InputType.TYPE_MASK_CLASS;
        int variacion = inputType & InputType.TYPE_MASK_VARIATION;
        return clase == InputType.TYPE_CLASS_NUMBER
                && variacion == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    /**
     * Contraseñas de texto (alfanuméricas, visibles o web) que deben iniciar en ModoTeclado.LETRAS.
     */
    public boolean isCampoContrasena() {
        int clase = inputType & InputType.TYPE_MASK_CLASS;
        if (clase != InputType.TYPE_CLASS_TEXT) return false;
        int variacion = inputType & InputType.TYPE_MASK_VARIATION;
        return variacion == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variacion == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variacion == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
    }

    /**
     * Indica si el campo actual es contraseña o PIN.
     */
    public boolean esCampoSensible() {
        return isCampoContrasena() || isPinNumerico();
    }

    /**
     * Bloquea auto-mayúsculas para campos no textuales y variaciones de texto
     * donde no corresponde capitalizar automáticamente (contraseñas, correos y URLs).
     */
    public boolean bloquearAutoMayusculasPorTipo() {
        int clase = inputType & InputType.TYPE_MASK_CLASS;
        if (clase != InputType.TYPE_CLASS_TEXT) return true;

        int variacion = inputType & InputType.TYPE_MASK_VARIATION;
        return variacion == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variacion == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variacion == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                || variacion == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || variacion == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
                || variacion == InputType.TYPE_TEXT_VARIATION_URI;
    }

    public int obtenerAccionIme() {
        return imeOptions & EditorInfo.IME_MASK_ACTION;
    }

    public boolean isMultilinea() {
        return (inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
    }

    public boolean isNoEnterAction() {
        return (imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
    }

    public ModoTeclado obtenerModoActual() {
        return modoActual;
    }

    public EstadoShift obtenerEstadoShift() {
        return estadoShift;
    }

    public void fijarEstadoShift(EstadoShift nuevoEstado) {
        this.estadoShift = nuevoEstado;
        this.shiftEsManual = true;
    }

    public void fijarShiftAutomatico(EstadoShift nuevoEstado) {
        this.estadoShift   = nuevoEstado;
        this.shiftEsManual = false;
    }

    public boolean isShiftManual() {
        return shiftEsManual;
    }

    public void consumirShiftSiEsNecesario() {
        estadoShift = estadoShift.consumir();
        shiftEsManual  = false;
    }

    public boolean isModificadorActivo(int codigoModificador) {
        if (codigoModificador == Constantes.CODIGO_SHIFT) {
            return estadoShift.estaActivo();
        }
        return modificadoresActivos.get(codigoModificador, false);
    }

    public void alternarModificador(int codigoModificador) {
        if (modificadoresActivos.get(codigoModificador, false)) {
            modificadoresActivos.delete(codigoModificador);
        } else {
            modificadoresActivos.put(codigoModificador, true);
        }
    }

    public void limpiarModificadores() {
        modificadoresActivos.clear();
        estadoShift = EstadoShift.APAGADO;
        shiftEsManual  = false;
    }
}
