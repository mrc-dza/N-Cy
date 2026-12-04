package com.ncy.manejadores;

import android.content.Context;
import android.content.SharedPreferences;
import com.ncy.datos.ClavesPreferencia;
import com.ncy.utilidades.ListaMRU;
import java.util.Arrays;
import java.util.List;

public class GestorEmojisRecientes {
    
    private static final int MAX_RECIENTES = 45;

    private final SharedPreferences prefs;
    private final ListaMRU<String> recientes;

    public GestorEmojisRecientes(Context context) {
        // Usamos la constante centralizada
        prefs = context.getSharedPreferences(ClavesPreferencia.PREFS_EMOJIS, Context.MODE_PRIVATE);
        recientes = new ListaMRU<>(MAX_RECIENTES);
        cargarRecientes();
    }

    private void cargarRecientes() {
        // Usamos la constante centralizada
        String guardados = prefs.getString(ClavesPreferencia.KEY_HISTORIAL_EMOJIS, "");
        if (!guardados.isEmpty()) {
            recientes.cargar(Arrays.asList(guardados.split(",")));
        }
    }

    public List<String> obtenerRecientes() {
        return recientes.obtenerTodos();
    }

    public void agregar(String emoji) {
        if (recientes.agregar(emoji)) {
            guardarRecientes();
        }
    }

    private void guardarRecientes() {
        // Usamos la constante centralizada
        prefs.edit().putString(ClavesPreferencia.KEY_HISTORIAL_EMOJIS, String.join(",", recientes.obtenerTodos())).apply();
    }
}