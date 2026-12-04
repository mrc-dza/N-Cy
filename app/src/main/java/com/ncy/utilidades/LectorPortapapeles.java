package com.ncy.utilidades;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.PersistableBundle;

public class LectorPortapapeles {

    private static final int MAX_CHARS_HISTORIAL = 20000;

    /**
     * Extrae el texto del portapapeles aplicando filtros de seguridad y tamaño
     * para guardar en el historial. Retorna null si es sensible, imagen o vacío.
     */
    public static String obtenerTextoSeguro(Context contexto, ClipboardManager clipboardManager) {
        if (clipboardManager == null || !clipboardManager.hasPrimaryClip()) return null;

        ClipData clip = clipboardManager.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) return null;

        ClipDescription desc = clip.getDescription();
        if (desc != null) {
            if (!desc.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) &&
                !desc.hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML)) {
                return null;
            }

            PersistableBundle extras = desc.getExtras();
            if (extras != null && extras.getBoolean("android.content.extra.IS_SENSITIVE")) {
                return null;
            }
        }

        CharSequence textoSeq = clip.getItemAt(0).coerceToText(contexto);
        if (textoSeq == null || textoSeq.length() == 0) return null;

        String textoFinal = textoSeq.toString();
        if (textoFinal.length() > MAX_CHARS_HISTORIAL) {
            int fin = MAX_CHARS_HISTORIAL;
            if (Character.isHighSurrogate(textoFinal.charAt(fin - 1))) {
                fin--;
            }
            return textoFinal.substring(0, fin);
        }

        return textoFinal;
    }

    /**
     * Extrae el texto actual del portapapeles para pegado directo del usuario,
     * ignorando URIs e imágenes para forzar el fallback nativo.
     */
    public static String obtenerTextoParaPegar(Context contexto, ClipboardManager clipboardManager) {
        if (clipboardManager == null || !clipboardManager.hasPrimaryClip()) return null;

        ClipData clip = clipboardManager.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) return null;

        ClipDescription descPegar = clip.getDescription();
        if (descPegar != null) {
            if (!descPegar.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) &&
                !descPegar.hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML)) {
                return null; // Es imagen, GIF o URI. Retorna null para que actúe el fallback.
            }
        }

        CharSequence textoSeq = clip.getItemAt(0).coerceToText(contexto);
        if (textoSeq == null || textoSeq.length() == 0) return null;

        return textoSeq.toString();
    }
}