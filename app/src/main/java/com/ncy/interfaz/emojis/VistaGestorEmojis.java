package com.ncy.interfaz.emojis;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.ncy.R;
import com.ncy.datos.DatosEmoji;
import com.ncy.manejadores.GestorEmojisRecientes;
import com.ncy.manejadores.ManejadorEntrada;
import com.ncy.modelo.DireccionGesto;
import com.ncy.modelo.TeclaAccion;
import com.ncy.utilidades.Constantes;
import com.ncy.utilidades.GestorTema;
import com.ncy.utilidades.TemaVisual;
import com.ncy.utilidades.UiHelper;

import java.util.List;

public class VistaGestorEmojis extends LinearLayout {

    private static final int BTN_ABC = 0;
    private static final int BTN_BORRAR = 10;
    private static final int OFFSET_CATEGORIA = 1;

    private static final long RETRASO_REPETICION_MS = 400;
    private static final long INTERVALO_REPETICION_MS = 50;

    private final GridView gridEmojis;
    private final AdaptadorEmojis adaptador;
    private final GestorEmojisRecientes gestorRecientes;
    private final TemaVisual tema;
    private final ManejadorEntrada manejador;
    private final TextView txtVacio;

    private int categoriaActual = DatosEmoji.CAT_RECIENTES;
    private PopupWindow popupActivo = null;

    private final int[] recursosCategorias = {
        0,
        R.drawable.ic_reloj,          // Categoría 0: Recientes
        R.drawable.ic_carita,         // Categoría 1: Caritas
        R.drawable.ic_oso,            // Categoría 2: Animales
        R.drawable.ic_hamburguesa,    // Categoría 3: Comida
        R.drawable.ic_balon,          // Categoría 4: Actividades
        R.drawable.ic_coche,          // Categoría 5: Viajes
        R.drawable.ic_foco,           // Categoría 6: Objetos
        R.drawable.ic_simbolos,       // Categoría 7: Símbolos
        R.drawable.ic_bandera,        // Categoría 8: Banderas
        R.drawable.ic_backspace       // Botón borrar
    };

    private final LinearLayout barraCategorias;

    private final Handler handlerBorrar = new Handler(Looper.getMainLooper());
    private final Runnable repetirBorrado = new Runnable() {
        @Override public void run() {
            manejador.borrarAtras();
            handlerBorrar.postDelayed(this, INTERVALO_REPETICION_MS);
        }
    };

    private final Runnable oyenteFinCarga = () -> {
        if (categoriaActual != DatosEmoji.CAT_RECIENTES) {
            cambiarCategoria(categoriaActual);
        }
    };

    public VistaGestorEmojis(Context contexto, ManejadorEntrada manejador, GestorEmojisRecientes gestorRecientes, GestorTema gestorTema, Runnable callbackCambioModo) {
        super(contexto);
        this.manejador = manejador;
        this.gestorRecientes = gestorRecientes;
        this.tema = gestorTema.obtenerTemaActivo();

        setOrientation(LinearLayout.VERTICAL);
        setBackgroundColor(tema.getColorFondoGeneral());
        sinFoco(this);

        gridEmojis = new GridView(contexto);
        gridEmojis.setNumColumns(9);
        gridEmojis.setVerticalSpacing(dpAPx(8));
        gridEmojis.setHorizontalSpacing(dpAPx(4));
        gridEmojis.setPadding(dpAPx(4), dpAPx(8), dpAPx(4), dpAPx(8));
        gridEmojis.setClipToPadding(false);
        gridEmojis.setFastScrollEnabled(false);

        sinFoco(gridEmojis);

        FrameLayout contenedorGrid = new FrameLayout(contexto);
        contenedorGrid.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1.0f));

        gridEmojis.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        txtVacio = new TextView(contexto);
        txtVacio.setGravity(Gravity.CENTER);
        txtVacio.setText(contexto.getString(R.string.emoji_sin_recientes));
        txtVacio.setTextColor(tema.getColorTextoVacio());
        txtVacio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        txtVacio.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        gridEmojis.setEmptyView(txtVacio);

        contenedorGrid.addView(gridEmojis);
        contenedorGrid.addView(txtVacio);

        List<String> iniciales = gestorRecientes.obtenerRecientes();

        adaptador = new AdaptadorEmojis(contexto, iniciales);
        gridEmojis.setAdapter(adaptador);

        gridEmojis.setOnItemClickListener((parent, view, position, id) ->
            enviarEmoji(adaptador.getItem(position)));

        gridEmojis.setOnItemLongClickListener((parent, view, position, id) -> {
            String emoji = adaptador.getItem(position);
            List<String> vars = DatosEmoji.obtenerVariaciones(emoji);
            if (vars != null && vars.size() > 1) {
                mostrarPopupVariaciones(view, vars);
                return true;
            }
            return false;
        });

        View separador = new View(contexto);
        separador.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, dpAPx(1)));
        separador.setBackgroundColor(tema.getColorSeparador());

        barraCategorias = new LinearLayout(contexto);
        barraCategorias.setOrientation(LinearLayout.HORIZONTAL);
        barraCategorias.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, dpAPx(45)));
        barraCategorias.setBackgroundColor(tema.getColorFondoBarra());
        sinFoco(barraCategorias);

        for (int i = 0; i < recursosCategorias.length; i++) {
            final int indice = i;
            View btn;

            if (indice == BTN_ABC) {
                TextView txt = new TextView(contexto);
                txt.setGravity(Gravity.CENTER);
                txt.setText("ABC");
                txt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                txt.setTypeface(null, Typeface.BOLD);
                txt.setTextColor(tema.getColorTextoPrincipal());
                btn = txt;
            } else {
                ImageView img = new ImageView(contexto);
                img.setImageResource(recursosCategorias[i]);
                img.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                int p = dpAPx(12);
                img.setPadding(p, p, p, p);

                if (indice == BTN_BORRAR) {
                    img.setColorFilter(tema.getColorTextoPrincipal());
                }
                btn = img;
            }

            sinFoco(btn);
            LayoutParams pBtn = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1.0f);
            btn.setLayoutParams(pBtn);
            btn.setBackgroundColor(Color.TRANSPARENT);

            if (indice == BTN_BORRAR) {
                configurarBotonBorrar(btn);
            } else {
                btn.setOnClickListener(v -> {
                    manejador.ejecutarVibracion();
                    if (indice == BTN_ABC) {
                        // procesarToque ya cambia el modo en EstadoTeclado y notifica a VistaTeclado
                        manejador.procesarToque(new TeclaAccion(Constantes.CODIGO_IR_A_LETRAS, "ABC"), DireccionGesto.CENTRO);
                    } else {
                        cambiarCategoria(indice - OFFSET_CATEGORIA);
                    }
                });
            }
            barraCategorias.addView(btn);
        }

        addView(contenedorGrid);
        addView(separador);
        addView(barraCategorias);
        actualizarEstiloBotones();
    }

    public void alMostrar() {
        if (categoriaActual == DatosEmoji.CAT_RECIENTES) {
            adaptador.actualizarDatos(gestorRecientes.obtenerRecientes());
        }
    }

    public void limpiarRecursos() {
        handlerBorrar.removeCallbacks(repetirBorrado);
        cerrarPopupActivo();
    }

    private void enviarEmoji(String emoji) {
        gestorRecientes.agregar(emoji);
        manejador.insertarEmoji(emoji);
    }

    private void configurarBotonBorrar(View btn) {
        btn.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.setPressed(true);
                    manejador.ejecutarVibracion();
                    manejador.borrarAtras();
                    handlerBorrar.postDelayed(repetirBorrado, RETRASO_REPETICION_MS);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.setPressed(false);
                    handlerBorrar.removeCallbacks(repetirBorrado);
                    return true;
            }
            return true;
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        DatosEmoji.setOyenteCarga(oyenteFinCarga);
    }

    @Override
    protected void onDetachedFromWindow() {
        handlerBorrar.removeCallbacks(repetirBorrado);
        // Reemplazar: DatosEmoji.setOyenteCarga(null);
        DatosEmoji.removerOyenteCarga(oyenteFinCarga);
        cerrarPopupActivo();
        super.onDetachedFromWindow();
    }

    private void cerrarPopupActivo() {
        if (popupActivo != null) {
            if (popupActivo.isShowing()) {
                popupActivo.dismiss();
            }
            popupActivo = null;
        }
    }

    private void mostrarPopupVariaciones(View vistaAncla, List<String> variaciones) {
        cerrarPopupActivo();

        GridLayout gridLayout = new GridLayout(getContext());
        gridLayout.setColumnCount(Math.min(variaciones.size(), 6));

        UiHelper.aplicarFondoCard(gridLayout, tema.getColorFondoBarra(), tema.getColorSeparador(), 12f);
        int padding = dpAPx(6);
        gridLayout.setPadding(padding, padding, padding, padding);

        PopupWindow popup = new PopupWindow(gridLayout, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setElevation(dpAPx(4));
        popup.setOnDismissListener(() -> {
            if (popupActivo == popup) popupActivo = null;
        });
        popupActivo = popup;

        int tamanoCelda = dpAPx(AdaptadorEmojis.CELDA_DP);

        for (String var : variaciones) {
            TextView txt = new TextView(getContext());
            txt.setText(var);
            txt.setTextSize(TypedValue.COMPLEX_UNIT_SP, AdaptadorEmojis.TEXTO_SP);
            txt.setGravity(Gravity.CENTER);
            txt.setLayoutParams(new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED)));
            txt.getLayoutParams().width = tamanoCelda;
            txt.getLayoutParams().height = tamanoCelda;
            txt.setBackgroundColor(Color.TRANSPARENT);
            txt.setIncludeFontPadding(false);

            txt.setOnClickListener(v -> {
                enviarEmoji(var);
                popup.dismiss();
            });
            gridLayout.addView(txt);
        }

        int[] loc = new int[2];
        vistaAncla.getLocationOnScreen(loc);

        gridLayout.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int popupWidth = gridLayout.getMeasuredWidth();
        int popupHeight = gridLayout.getMeasuredHeight();

        int x = loc[0] + (vistaAncla.getWidth() / 2) - (popupWidth / 2);
        int y = loc[1] - popupHeight - dpAPx(8);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        if (x < dpAPx(8)) x = dpAPx(8);
        if (x + popupWidth > screenWidth - dpAPx(8)) x = screenWidth - popupWidth - dpAPx(8);

        popup.showAtLocation(vistaAncla, Gravity.NO_GRAVITY, x, y);
    }

    private void cambiarCategoria(int nueva) {
        categoriaActual = nueva;

        if (DatosEmoji.isCargando()) {
            txtVacio.setText(getContext().getString(R.string.emoji_cargando));
        } else if (nueva == DatosEmoji.CAT_RECIENTES) {
            txtVacio.setText(getContext().getString(R.string.emoji_sin_recientes));
        } else {
            txtVacio.setText(getContext().getString(R.string.emoji_categoria_vacia));
        }

        List<String> datos = (nueva == DatosEmoji.CAT_RECIENTES) ?
            gestorRecientes.obtenerRecientes() : DatosEmoji.obtenerCategoria(nueva);

        adaptador.actualizarDatos(datos);
        gridEmojis.setSelection(0);
        actualizarEstiloBotones();
    }

    private void actualizarEstiloBotones() {
        for (int i = OFFSET_CATEGORIA; i < BTN_BORRAR; i++) {
            ImageView btn = (ImageView) barraCategorias.getChildAt(i);
            if ((i - OFFSET_CATEGORIA) == categoriaActual) {
                btn.setColorFilter(tema.getColorAcento());
                btn.setAlpha(1.0f);
            } else {
                btn.setColorFilter(tema.getColorTextoPrincipal());
                btn.setAlpha(0.5f);
            }
        }
    }

    private static void sinFoco(View v) {
        v.setFocusable(false);
        v.setFocusableInTouchMode(false);
    }

    private int dpAPx(int dp) {
        return UiHelper.dpAPx(getResources(), dp);
    }
}