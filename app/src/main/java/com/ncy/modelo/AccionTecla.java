package com.ncy.modelo;

import com.ncy.utilidades.Constantes;
import java.util.HashMap;
import java.util.Map;

public enum AccionTecla {
    // EDICIÓN
    BORRAR(Constantes.CODIGO_BORRAR, TipoManejador.EDICION, true, false),
    BORRAR_PALABRA(Constantes.CODIGO_BORRAR_PALABRA, TipoManejador.EDICION, true, false),
    SUPRIMIR_PALABRA(Constantes.CODIGO_SUPRIMIR_PALABRA, TipoManejador.EDICION, false, false),
    ENTER(Constantes.CODIGO_ENTER, TipoManejador.EDICION, false, false),
    ESPACIO(Constantes.CODIGO_ESPACIO, TipoManejador.EDICION, true, false),
    TAB(Constantes.CODIGO_TAB, TipoManejador.EDICION, false, false),
    LIMPIAR(Constantes.CODIGO_LIMPIAR, TipoManejador.EDICION, false, false),
    CURSOR_IZQUIERDA(Constantes.CODIGO_CURSOR_IZQUIERDA, TipoManejador.EDICION, true, true),
    CURSOR_DERECHA(Constantes.CODIGO_CURSOR_DERECHA, TipoManejador.EDICION, true, true),
    CURSOR_ARRIBA(Constantes.CODIGO_CURSOR_ARRIBA, TipoManejador.EDICION, true, true),
    CURSOR_ABAJO(Constantes.CODIGO_CURSOR_ABAJO, TipoManejador.EDICION, true, true),

    // HARDWARE
    FLECHA_ARRIBA(Constantes.CODIGO_FLECHA_ARRIBA, TipoManejador.HARDWARE, true, false),
    FLECHA_ABAJO(Constantes.CODIGO_FLECHA_ABAJO, TipoManejador.HARDWARE, true, false),
    FLECHA_IZQUIERDA(Constantes.CODIGO_FLECHA_IZQUIERDA, TipoManejador.HARDWARE, true, false),
    FLECHA_DERECHA(Constantes.CODIGO_FLECHA_DERECHA, TipoManejador.HARDWARE, true, false),
    REPAG(Constantes.CODIGO_REPAG, TipoManejador.HARDWARE, true, false),
    AVPAG(Constantes.CODIGO_AVPAG, TipoManejador.HARDWARE, true, false),
    HOME(Constantes.CODIGO_HOME, TipoManejador.HARDWARE, false, false),
    END(Constantes.CODIGO_END, TipoManejador.HARDWARE, false, false),
    SUPRIMIR(Constantes.CODIGO_SUPRIMIR, TipoManejador.HARDWARE, true, false),
    INSERT(Constantes.CODIGO_INSERT, TipoManejador.HARDWARE, false, false),
    SCROLL_LOCK(Constantes.CODIGO_SCROLL_LOCK, TipoManejador.HARDWARE, false, false),
    UNDO(Constantes.CODIGO_UNDO, TipoManejador.HARDWARE, false, false),
    REDO(Constantes.CODIGO_REDO, TipoManejador.HARDWARE, false, false),
    ESC(Constantes.CODIGO_ESC, TipoManejador.HARDWARE, false, false),

    // PORTAPAPELES
    COPIAR(Constantes.CODIGO_COPIAR, TipoManejador.PORTAPAPELES, false, false),
    PEGAR(Constantes.CODIGO_PEGAR, TipoManejador.PORTAPAPELES, false, false),
    SELECCIONAR_TODO(Constantes.CODIGO_SELECCIONAR_TODO, TipoManejador.PORTAPAPELES, false, false),
    CORTAR(Constantes.CODIGO_CORTAR, TipoManejador.PORTAPAPELES, false, false),
    PEGAR_TEXTO_PLANO(Constantes.CODIGO_PEGAR_TEXTO_PLANO, TipoManejador.PORTAPAPELES, false, false),
    LIMPIAR_HISTORIAL(Constantes.CODIGO_LIMPIAR_HISTORIAL, TipoManejador.PORTAPAPELES, false, false),

    // MODOS
    IR_A_SIMBOLOS(Constantes.CODIGO_IR_A_SIMBOLOS, TipoManejador.MODOS, false, false),
    IR_A_LETRAS(Constantes.CODIGO_IR_A_LETRAS, TipoManejador.MODOS, false, false),
    IR_A_PORTAPAPELES(Constantes.CODIGO_IR_A_PORTAPAPELES, TipoManejador.MODOS, false, false),
    IR_A_EMOJIS(Constantes.CODIGO_IR_A_EMOJIS, TipoManejador.MODOS, false, false),
    CAMBIAR_TECLADO(Constantes.CODIGO_CAMBIAR_TECLADO, TipoManejador.MODOS, false, false),
    ELEGIR_TECLADO(Constantes.CODIGO_ELEGIR_TECLADO, TipoManejador.MODOS, false, false),
    IR_A_NUMEROS(Constantes.CODIGO_IR_A_NUMEROS, TipoManejador.MODOS, false, false),

    DESCONOCIDO(0, TipoManejador.NINGUNO, false, false);

    public enum TipoManejador {
        EDICION, HARDWARE, PORTAPAPELES, MODOS, NINGUNO
    }

    private final int codigo;
    private final TipoManejador handler;
    private final boolean repetible;
    private final boolean esSlider;

    AccionTecla(int codigo, TipoManejador handler, boolean repetible, boolean esSlider) {
        this.codigo = codigo;
        this.handler = handler;
        this.repetible = repetible;
        this.esSlider = esSlider;
    }

    public int getCodigo() { return codigo; }
    public TipoManejador getHandler() { return handler; }
    public boolean isRepetible() { return repetible; }
    public boolean isSlider() { return esSlider; }

    private static final Map<Integer, AccionTecla> MAPA = new HashMap<>();
    static {
        for (AccionTecla a : values()) {
            if (a != DESCONOCIDO) MAPA.put(a.codigo, a);
        }
    }

    public static AccionTecla porCodigo(int codigo) {
        return MAPA.getOrDefault(codigo, DESCONOCIDO);
    }
}