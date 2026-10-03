package com.ncy.datos;

import android.content.Context;
import android.graphics.Paint;
import android.util.Log;

import com.ncy.R;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatosEmoji {

    public static final int CAT_RECIENTES   = 0;
    public static final int CAT_CARITAS     = 1;
    public static final int CAT_ANIMALES    = 2;
    public static final int CAT_COMIDA      = 3;
    public static final int CAT_ACTIVIDADES = 4;
    public static final int CAT_VIAJES      = 5;
    public static final int CAT_OBJETOS     = 6;
    public static final int CAT_SIMBOLOS    = 7;
    public static final int CAT_BANDERAS    = 8;

    private static final String TAG = "NCy.DatosEmoji";

    private static final String[] TONOS = {
        "\uD83C\uDFFB", "\uD83C\uDFFC", "\uD83C\uDFFD", "\uD83C\uDFFE", "\uD83C\uDFFF"
    };

    private static volatile List<List<String>> categorias = null;
    private static volatile Map<String, List<String>> variaciones = null;

    public static synchronized void inicializar(Context contexto) {
        if (categorias != null) return;

        // Inicializamos las 9 categorías (0 al 8)
        List<List<String>> cats = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) cats.add(new ArrayList<>());
        Map<String, List<String>> vars = new HashMap<>();

        Paint paint = new Paint(); 

        try (InputStream is = contexto.getResources().openRawResource(R.raw.emojis);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {

            String linea;
            int contador = 0;
            String baseActual = "";

            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.contains(" ")) continue;

                // Obtenemos la categoría exacta basada en el número de línea
                int categoriaActual = obtenerCategoriaPorLinea(contador);

                boolean soportado = paint.hasGlyph(linea); 

                if (tieneTonoPiel(linea)) {
                    if (soportado && !baseActual.isEmpty()) {
                        List<String> lista = vars.get(baseActual);
                        if (lista == null) {
                            lista = new ArrayList<>();
                            lista.add(baseActual);
                            vars.put(baseActual, lista);
                        }
                        lista.add(linea);
                        vars.put(linea, lista);
                    }
                } else {
                    baseActual = linea;
                    if (soportado) {
                        cats.get(categoriaActual).add(baseActual);
                    }
                }
                contador++; 
            }

            categorias = cats;
            variaciones = vars;

        } catch (Exception e) {
            Log.e(TAG, "No se pudieron cargar los emojis", e);
        }
    }

    // Mapa maestro que corrige el desfase y asigna los bloques de texto a las categorías de la UI
    private static int obtenerCategoriaPorLinea(int linea) {
        if (linea < 2589) return CAT_CARITAS;     // 0 - 2588: Caritas y Personas (Incluye manos)
        if (linea < 2749) return CAT_ANIMALES;    // 2589 - 2748: Animales
        if (linea < 2880) return CAT_COMIDA;      // 2749 - 2879: Comida
        if (linea < 3099) return CAT_VIAJES;      // 2880 - 3098: Viajes (En el texto está antes que actividades)
        if (linea < 3184) return CAT_ACTIVIDADES; // 3099 - 3183: Actividades (Balones)
        if (linea < 3450) return CAT_OBJETOS;     // 3184 - 3449: Objetos (Foco, camisas)
        if (linea < 3674) return CAT_SIMBOLOS;    // 3450 - 3673: Símbolos
        return CAT_BANDERAS;                      // 3674 en adelante: Banderas
    }

    public static List<String> obtenerCategoria(int indice) {
        List<List<String>> c = categorias;
        if (c != null && indice >= 0 && indice < c.size()) return c.get(indice);
        return Collections.emptyList();
    }

    public static List<String> obtenerVariaciones(String emoji) {
        Map<String, List<String>> v = variaciones;
        return (v == null) ? null : v.get(emoji);
    }

    private static boolean tieneTonoPiel(String emoji) {
        for (String tono : TONOS) {
            if (emoji.contains(tono)) return true;
        }
        return false;
    }
}