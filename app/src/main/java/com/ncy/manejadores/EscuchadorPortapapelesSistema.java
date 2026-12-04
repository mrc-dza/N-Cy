package com.ncy.manejadores;

import android.content.ClipDescription;
import android.os.PersistableBundle;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

public class EscuchadorPortapapelesSistema {

    private final Context contexto;
    private final ClipboardManager clipboardManager;
    private final GestorPortapapeles gestor;
    
    // AÑADIDO: Guardamos la referencia del listener para poder eliminarlo después
    private final ClipboardManager.OnPrimaryClipChangedListener listener;

    public EscuchadorPortapapelesSistema(Context contexto, GestorPortapapeles gestor) {
        this.contexto = contexto;
        this.gestor = gestor;
        this.clipboardManager = (ClipboardManager) contexto.getSystemService(Context.CLIPBOARD_SERVICE);

        this.listener = () -> {
            String textoSeguro = com.ncy.utilidades.LectorPortapapeles.obtenerTextoSeguro(contexto, clipboardManager);
            if (textoSeguro != null) {
                gestor.agregar(textoSeguro);
            }
        };

        clipboardManager.addPrimaryClipChangedListener(this.listener);
    }

    // AÑADIDO: Método para limpiar la memoria cuando el servicio se destruye
    public void destruir() {
        if (clipboardManager != null && listener != null) {
            clipboardManager.removePrimaryClipChangedListener(listener);
        }
    }
}