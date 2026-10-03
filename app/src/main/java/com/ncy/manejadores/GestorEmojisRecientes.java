package com.ncy.manejadores;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class GestorEmojisRecientes {
    
    private static final String PREFS_NAME = "ncy_emojis_recientes";
    private static final String KEY_EMOJIS = "historial";
    private static final int MAX_RECIENTES = 45; // 5 filas aprox en la cuadrícula

    private final SharedPreferences prefs;
    private final List<String> recientes;

    public GestorEmojisRecientes(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        recientes = new ArrayList<>();
        cargarRecientes();
    }

    private void cargarRecientes() {
        String guardados = prefs.getString(KEY_EMOJIS, "");
        if (!guardados.isEmpty()) {
            for (String e : guardados.split(",")) {
                if (!e.isEmpty()) recientes.add(e);
            }
        }
    }

    public List<String> obtenerRecientes() {
        return new ArrayList<>(recientes);
    }

    public void agregar(String emoji) {
        // Evita escrituras innecesarias en disco si el emoji ya es el más reciente
        if (!recientes.isEmpty() && recientes.get(0).equals(emoji)) return;

        // Remover si ya existe para ponerlo al principio de la lista
        recientes.remove(emoji);
        recientes.add(0, emoji);

        // Controlar el tamaño máximo
        if (recientes.size() > MAX_RECIENTES) {
            recientes.remove(recientes.size() - 1);
        }
        guardarRecientes();
    }

    private void guardarRecientes() {
        prefs.edit().putString(KEY_EMOJIS, String.join(",", recientes)).apply();
    }
}