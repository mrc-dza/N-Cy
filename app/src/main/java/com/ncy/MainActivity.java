package com.ncy;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.WindowInsets;

import com.ncy.utilidades.DetectorEstadoIme;
import com.ncy.utilidades.TemaVisualUI;
import com.ncy.utilidades.UiHelper;

public class MainActivity extends Activity {

    private View raizMain, lineaProgreso;
    private TextView txtTituloMain, txtSubtituloMain, tituloPaso1, circuloPaso1, circuloPaso2, 
                     subtextoPaso1, tituloPaso2, subtextoPaso2, btnPaso1, btnPaso2;
    private LinearLayout cardPaso1, cardPaso2;
    private ImageView btnConfiguraciones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        raizMain = findViewById(R.id.raizMain);
        txtTituloMain = findViewById(R.id.txtTituloMain);
        txtSubtituloMain = findViewById(R.id.txtSubtituloMain);
        tituloPaso1 = findViewById(R.id.tituloPaso1);
        cardPaso1 = findViewById(R.id.cardPaso1);
        cardPaso2 = findViewById(R.id.cardPaso2);
        circuloPaso1 = findViewById(R.id.circuloPaso1);
        circuloPaso2 = findViewById(R.id.circuloPaso2);
        subtextoPaso1 = findViewById(R.id.subtextoPaso1);
        tituloPaso2 = findViewById(R.id.tituloPaso2);
        subtextoPaso2 = findViewById(R.id.subtextoPaso2);
        btnPaso1 = findViewById(R.id.btnPaso1);
        btnPaso2 = findViewById(R.id.btnPaso2);
        lineaProgreso = findViewById(R.id.lineaProgreso);
        btnConfiguraciones = findViewById(R.id.btnConfiguraciones);

        raizMain.setOnApplyWindowInsetsListener((v, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                             insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        
        cardPaso1.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        cardPaso2.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        btnConfiguraciones.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        TemaVisualUI temaUI = AppServicios.getGestorTemaUI().obtenerTemaActivo();

        raizMain.setBackgroundColor(temaUI.getColorFondoGeneral());
        txtTituloMain.setTextColor(temaUI.getColorAcento());
        txtSubtituloMain.setTextColor(temaUI.getColorTextoSecundario());
        tituloPaso1.setTextColor(temaUI.getColorTextoPrincipal());
        btnConfiguraciones.setColorFilter(temaUI.getColorTextoPrincipal());
        
        actualizarEstado(temaUI);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Cuando el diálogo de selección de teclado se cierra, actualiza al instante
        if (hasFocus) {
            TemaVisualUI temaUI = AppServicios.getGestorTemaUI().obtenerTemaActivo();
            actualizarEstado(temaUI);
        }
    }

    private void actualizarEstado(TemaVisualUI tema) {
        boolean hab = DetectorEstadoIme.estaHabilitado(this);
        boolean sel = DetectorEstadoIme.estaSeleccionado(this);
        float rCard = 12f;

        // ================= PASO 1 (Habilitar) =================
        circuloPaso1.setText("1"); 
        circuloPaso1.setTextColor(tema.getColorTextoSobreAcento());
        UiHelper.aplicarFondoCirculo(circuloPaso1, tema.getColorAcento());
        
        lineaProgreso.setBackgroundColor(hab ? tema.getColorAcento() : tema.getColorBordeCard());
        
        subtextoPaso1.setText(getString(hab ? R.string.main_step1_desc_on : R.string.main_step1_desc_off));
        subtextoPaso1.setTextColor(hab ? tema.getColorAcento() : tema.getColorTextoSecundario());
        
        btnPaso1.setVisibility(hab ? View.GONE : View.VISIBLE);
        btnPaso1.setTextColor(tema.getColorTextoSobreAcento());
        UiHelper.aplicarFondoPill(btnPaso1, tema.getColorAcento(), getResources());
        
        UiHelper.aplicarFondoCard(cardPaso1, tema.getColorFondoCard(), hab ? tema.getColorBordeCard() : tema.getColorBordeCardActivo(), rCard);

        // ================= PASO 2 (Seleccionar) =================
        tituloPaso2.setTextColor(tema.getColorTextoPrincipal());
        
        // AQUÍ ESTÁ LA MEJORA: El texto cambia a verde y muestra el mensaje de éxito
        subtextoPaso2.setText(getString(sel ? R.string.main_banner_active : R.string.main_step2_desc));
        subtextoPaso2.setTextColor(sel ? tema.getColorAcento() : tema.getColorTextoSecundario());
        
        circuloPaso2.setText("2"); 
        circuloPaso2.setTextColor(hab ? tema.getColorTextoSobreAcento() : tema.getColorTextoPrincipal());
        UiHelper.aplicarFondoCirculo(circuloPaso2, hab ? tema.getColorAcento() : tema.getColorFondoCirculo());
        
        btnPaso2.setVisibility(sel ? View.GONE : View.VISIBLE);
        btnPaso2.setText(getString(R.string.main_step2_btn_on)); 
        btnPaso2.setTextColor(hab ? tema.getColorTextoSobreAcento() : tema.getColorTextoPrincipal());
        UiHelper.aplicarFondoPill(btnPaso2, hab ? tema.getColorAcento() : tema.getColorFondoCard(), getResources());
        
        boolean enfocarPaso2 = hab && !sel;
        UiHelper.aplicarFondoCard(cardPaso2, tema.getColorFondoCard(), enfocarPaso2 ? tema.getColorBordeCardActivo() : tema.getColorBordeCard(), rCard);
    }
}