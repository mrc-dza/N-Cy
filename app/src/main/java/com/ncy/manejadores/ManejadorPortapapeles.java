package com.ncy.manejadores;

import com.ncy.R;
import java.util.function.Supplier;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.view.inputmethod.InputConnection;
import com.ncy.utilidades.Constantes;

public class ManejadorPortapapeles {

    private final ClipboardManager  clipboardManager;
    private final Context           contexto;
    private final GestorPortapapeles gestor;
    private final Supplier<InputConnection> proveedorConexion;

    public ManejadorPortapapeles(Context contexto,
                                  GestorPortapapeles gestor,
                                  ClipboardManager clipboardManager,
                                  Supplier<InputConnection> proveedorConexion) {
        this.contexto         = contexto;
        this.gestor           = gestor;
        this.clipboardManager = clipboardManager;
        this.proveedorConexion = proveedorConexion;
    }

    public GestorPortapapeles obtenerGestor() { 
        return gestor;
    }

    public void procesarAccion(int codigo) {
        // P-04: Extraer la limpieza de historial antes del chequeo de conexión
        if (codigo == Constantes.CODIGO_LIMPIAR_HISTORIAL) {
            // Vaciar solo los temporales por defecto para proteger los elementos fijados
            gestor.limpiarTemporales(); 
            return;
        }
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;
        
        switch (codigo) {
            case Constantes.CODIGO_COPIAR -> copiar();
            case Constantes.CODIGO_PEGAR -> pegar();
            case Constantes.CODIGO_SELECCIONAR_TODO -> conexion.performContextMenuAction(android.R.id.selectAll);
            case Constantes.CODIGO_CORTAR -> conexion.performContextMenuAction(android.R.id.cut);
            case Constantes.CODIGO_PEGAR_TEXTO_PLANO -> pegarTextoPlano();
        }
    }

    public void pegarTexto(String texto) {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null || texto == null) return;
        conexion.commitText(texto, 1);
    }

    private void copiar() {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;
        CharSequence sel = conexion.getSelectedText(0);
        if (sel != null && sel.length() > 0) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText(contexto.getString(R.string.etiqueta_copiado), sel));
        }
    }


    private void pegar() {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;

        String texto = com.ncy.utilidades.LectorPortapapeles.obtenerTextoParaPegar(contexto, clipboardManager);
        if (texto != null) {
            conexion.commitText(texto, 1);
        } else {
            conexion.performContextMenuAction(android.R.id.paste);
        }
    }

    private void pegarTextoPlano() {
        InputConnection conexion = proveedorConexion.get();
        if (conexion == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!conexion.performContextMenuAction(android.R.id.pasteAsPlainText)) {
                pegar();
            }
        } else {
            pegar();
        }
    }

}