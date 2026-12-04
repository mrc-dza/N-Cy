package com.ncy.datos;

import android.content.Context;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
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
import java.util.Locale;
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

    private static volatile boolean cargando = true;
    private static volatile Runnable oyenteCarga;

    public static boolean isCargando() {
        return cargando;
    }

    public static void setOyenteCarga(Runnable oyente) {
        oyenteCarga = oyente;
        if (!cargando && oyente != null) {
            new Handler(Looper.getMainLooper()).post(oyente);
        }
    }

    public static void removerOyenteCarga(Runnable oyente) {
        if (oyenteCarga == oyente) {
            oyenteCarga = null;
        }
    }

    public static synchronized void inicializar(Context contexto) {
        if (categorias != null) return;

        List<List<String>> cats = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) cats.add(new ArrayList<>());
        Map<String, List<String>> vars = new HashMap<>();

        Paint paint = new Paint();

        try (InputStream is = contexto.getResources().openRawResource(R.raw.emojis);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {

            String linea;
            int categoriaActual = CAT_CARITAS;
            String baseActual = "";
            boolean primeraLinea = true;

            while ((linea = reader.readLine()) != null) {
                if (primeraLinea) {
                    linea = linea.replace("\uFEFF", "");
                    primeraLinea = false;
                }

                linea = linea.trim();
                if (linea.isEmpty()) continue;

                if (linea.startsWith("#")) {
                    categoriaActual = parsearCategoriaMarcador(linea);
                    continue;
                }

                if (linea.contains(" ")) continue;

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
            }

            categorias = cats;
            variaciones = vars;

        } catch (Exception e) {
            Log.e(TAG, "No se pudieron cargar los emojis", e);
        } finally {
            cargando = false;
            Runnable oyente = oyenteCarga;
            if (oyente != null) {
                new Handler(Looper.getMainLooper()).post(oyente);
            }
        }
    }

    private static int parsearCategoriaMarcador(String linea) {
        String cat = linea.toUpperCase(Locale.ROOT);
        if (cat.contains("CARITA") || cat.contains("PERSONA")) return CAT_CARITAS;
        if (cat.contains("ANIMAL") || cat.contains("NATURALEZA")) return CAT_ANIMALES;
        if (cat.contains("COMIDA") || cat.contains("BEBIDA")) return CAT_COMIDA;
        if (cat.contains("ACTIVIDAD") || cat.contains("DEPORTE")) return CAT_ACTIVIDADES;
        if (cat.contains("VIAJE") || cat.contains("LUGAR")) return CAT_VIAJES;
        if (cat.contains("OBJETO")) return CAT_OBJETOS;
        if (cat.contains("SIMBOLO") || cat.contains("SÍMBOLO")) return CAT_SIMBOLOS;
        if (cat.contains("BANDERA")) return CAT_BANDERAS;
        return CAT_CARITAS;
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