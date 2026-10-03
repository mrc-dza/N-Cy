package com.ncy.interfaz;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;

import com.ncy.utilidades.GestorTema;
import com.ncy.utilidades.TemaVisual; 
import com.ncy.datos.RepositorioConfiguracion;
import com.ncy.estado.EstadoTeclado;
import com.ncy.estado.ModoTeclado;
import com.ncy.interfaz.emojis.VistaGestorEmojis;
import com.ncy.manejadores.GestorEmojisRecientes;
import com.ncy.manejadores.ManejadorEntrada;
import com.ncy.manejadores.ManejadorPortapapeles;
import com.ncy.teclado.LayoutTeclado;

public class VistaTeclado extends LinearLayout {

    private final ManejadorEntrada      manejador;
    private final EstadoTeclado         estado;
    private final ManejadorPortapapeles manejadorPortapapeles;
    private final LayoutTeclado         layout;
    private final VistaTeclasXml        vistaTeclasXml;
    private final LinearLayout          contenedorPortapapeles;
    private final LinearLayout          contenedorEmojis;
    private final ReconstruibleTeclado  callbackReconstruccion;
    private final GestorTema            gestorTema;
    private final GestorEmojisRecientes gestorEmojis;
    
    private boolean reconstruccionPendiente = false;

    private ModoTeclado modoActualMostrado = null;
    private int anchoAnterior = -1;
    private int altoAnterior = -1;

    public VistaTeclado(Context contexto, ManejadorEntrada manejador,
                        EstadoTeclado estado, ManejadorPortapapeles manejadorPortapapeles,
                        GestorEmojisRecientes gestorEmojis,
                        ReconstruibleTeclado callbackReconstruccion, GestorTema gestorTema, 
                        RepositorioConfiguracion repoCfg) {
        super(contexto);
        this.manejador             = manejador;
        this.estado                = estado;
        this.manejadorPortapapeles = manejadorPortapapeles;
        this.gestorEmojis          = gestorEmojis;
        this.callbackReconstruccion = callbackReconstruccion;
        this.gestorTema            = gestorTema;

        setOrientation(LinearLayout.VERTICAL);
        setBackgroundColor(gestorTema.obtenerTemaActivo().getColorFondoGeneral());

        this.layout         = new LayoutTeclado(contexto, repoCfg, estado, gestorTema);
        this.vistaTeclasXml = new VistaTeclasXml(contexto, manejador, estado, layout, gestorTema);

        this.vistaTeclasXml.setListenerModo(this::reconstruirYRedibujar);

        this.contenedorPortapapeles = new LinearLayout(contexto);
        this.contenedorPortapapeles.setOrientation(LinearLayout.VERTICAL);
        this.contenedorPortapapeles.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        this.contenedorPortapapeles.setVisibility(GONE);

        this.contenedorEmojis = new LinearLayout(contexto);
        this.contenedorEmojis.setOrientation(LinearLayout.VERTICAL);
        this.contenedorEmojis.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        this.contenedorEmojis.setVisibility(GONE);

        addView(vistaTeclasXml, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        addView(contenedorPortapapeles);
        addView(contenedorEmojis);
    }

    private void solicitarReconstruccion() {
        if (!reconstruccionPendiente) {
            reconstruccionPendiente = true;
            post(() -> {
                reconstruccionPendiente = false;
                reconstruirYRedibujar();
            });
        }
    }

    public void aplicarTema(TemaVisual tema) {
        setBackgroundColor(tema.getColorFondoGeneral());
        if (vistaTeclasXml != null) {
            vistaTeclasXml.aplicarTema(tema);
        }
        if (contenedorPortapapeles != null) {
            contenedorPortapapeles.removeAllViews();
        }
        if (contenedorEmojis != null) {
            contenedorEmojis.removeAllViews();
        }
        layout.invalidarCache();
        reconstruirYRedibujar();
    }

    public void reconstruirYRedibujar() {
        ModoTeclado modo = estado.obtenerModoActual();
        modoActualMostrado = modo;

        int anchoPantalla = getWidth() > 0 ? getWidth() : getResources().getDisplayMetrics().widthPixels;
        layout.construirTeclado(anchoPantalla, modo);
        int altoRefActual = layout.obtenerAltoReferencia();

        if ((anchoAnterior != -1 && anchoAnterior != anchoPantalla) || 
            (altoAnterior != -1 && altoAnterior != altoRefActual)) {
            contenedorPortapapeles.removeAllViews();
            contenedorEmojis.removeAllViews();
        }
        
        anchoAnterior = anchoPantalla;
        altoAnterior = altoRefActual;

        if (modo == ModoTeclado.PORTAPAPELES) {
            vistaTeclasXml.setVisibility(GONE);
            contenedorEmojis.setVisibility(GONE);
            contenedorPortapapeles.setVisibility(VISIBLE);

            if (contenedorPortapapeles.getChildCount() == 0) {
                new ConstructorVistaPortapapeles(getContext(), manejador, estado, manejadorPortapapeles, layout, gestorTema)
                        .ensamblar(contenedorPortapapeles, this::solicitarReconstruccion, anchoPantalla);
            }
        } else if (modo == ModoTeclado.EMOJIS) {
            vistaTeclasXml.setVisibility(GONE);
            contenedorPortapapeles.setVisibility(GONE);
            contenedorEmojis.setVisibility(VISIBLE);

            if (contenedorEmojis.getChildCount() == 0) {
                VistaGestorEmojis vistaEmojis = new VistaGestorEmojis(getContext(), manejador, gestorEmojis, gestorTema, this::reconstruirYRedibujar);
                contenedorEmojis.addView(vistaEmojis, new LayoutParams(LayoutParams.MATCH_PARENT, altoRefActual));
            } else {
                View panel = contenedorEmojis.getChildAt(0);
                panel.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, altoRefActual));
                if (panel instanceof VistaGestorEmojis) {
                    ((VistaGestorEmojis) panel).alMostrar();
                }
            }
        } else {
            contenedorPortapapeles.setVisibility(GONE);
            contenedorEmojis.setVisibility(GONE);
            vistaTeclasXml.setVisibility(VISIBLE);
        }

        vistaTeclasXml.requestLayout();
        contenedorPortapapeles.requestLayout();
        contenedorEmojis.requestLayout();
        requestLayout();
        
        vistaTeclasXml.invalidate();
        contenedorPortapapeles.invalidate();
        contenedorEmojis.invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (estado.obtenerModoActual() != modoActualMostrado) {
            solicitarReconstruccion();
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    public void redibujar() {
        vistaTeclasXml.invalidate();
        contenedorPortapapeles.invalidate();
        contenedorEmojis.invalidate();
    }
}