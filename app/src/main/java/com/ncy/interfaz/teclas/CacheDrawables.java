package com.ncy.interfaz.teclas;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.LongSparseArray;

public class CacheDrawables {

    private final LongSparseArray<Drawable> cache = new LongSparseArray<>();
    private final Context contexto;

    public CacheDrawables(Context contexto) {
        this.contexto = contexto;
    }

    public Drawable obtener(int resId, int tinte) {
        if (resId == 0) return null;

        // Empaquetar resId (32b altos) y tinte (32b bajos) en un primitivo de 64 bits
        long clave = ((long) resId << 32) | (tinte & 0xFFFFFFFFL);

        Drawable hit = cache.get(clave);
        if (hit != null) return hit;

        Drawable nuevo = contexto.getDrawable(resId);
        if (nuevo == null) return null;
        
        nuevo = nuevo.mutate();
        nuevo.setTint(tinte);
        cache.put(clave, nuevo);
        return nuevo;
    }

    public void limpiar() {
        cache.clear();
    }
}