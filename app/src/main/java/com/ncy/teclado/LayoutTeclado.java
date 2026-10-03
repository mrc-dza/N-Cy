package com.ncy.teclado;

import android.content.Context;

import com.ncy.datos.RepositorioConfiguracion;
import com.ncy.estado.EstadoTeclado;
import com.ncy.estado.ModoTeclado;
import com.ncy.modelo.Tecla;
import com.ncy.utilidades.LectorXML;
import com.ncy.utilidades.GestorTema;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class LayoutTeclado {

    private final Map<ModoTeclado, List<List<Tecla>>> cacheCalculado = new EnumMap<>(ModoTeclado.class);
    private List<List<Tecla>> matrizActual = new ArrayList<>();

    private int altoTotalTeclado;
    private int altoReferencia = 0;

    private final Context contexto;
    private final RepositorioConfiguracion repositorioConfig;
    private final EstadoTeclado estadoTeclado;
    private final GestorTema gestorTema;

    private int anchoAnterior = -1;
    private int paginaCargada = 1;
    private int altoFilaBase;
    
    private boolean mostrarBarraBase = true;
    private boolean esHorizontalCache = false;

    public LayoutTeclado(Context contexto, RepositorioConfiguracion repositorioConfig, EstadoTeclado estadoTeclado, GestorTema gestorTema) {
        this.contexto = contexto;
        this.repositorioConfig = repositorioConfig;
        this.estadoTeclado = estadoTeclado;
        this.gestorTema = gestorTema;
        float densidad = contexto.getResources().getDisplayMetrics().density;
        this.altoFilaBase = Math.round(gestorTema.obtenerTemaActivo().getAlturaFilaBaseDp() * densidad);
    }


    public int calcularAltoReferencia() {
        actualizarConfiguracionSiCambio();
        if (altoReferencia > 0) return altoReferencia;

        List<List<Tecla>> filasRef = cacheCalculado.get(ModoTeclado.LETRAS);
        if (filasRef == null) {
            filasRef = parsearXmlParaModo(ModoTeclado.LETRAS);
        }
        
        return calcularAltoDesdeFilas(filasRef);
    }

    public void construirTeclado(int anchoPantalla, ModoTeclado modoActual) {
        actualizarConfiguracionSiCambio();
        int paginaActual = estadoTeclado.obtenerPaginaBarra();

        if (anchoPantalla != anchoAnterior || paginaActual != paginaCargada) {
            invalidarCache();
            anchoAnterior = anchoPantalla;
            paginaCargada = paginaActual;
        }

        if (altoReferencia == 0) {

            List<List<Tecla>> letrasCrudas = parsearXmlParaModo(ModoTeclado.LETRAS);
            altoReferencia = calcularAltoDesdeFilas(letrasCrudas);

            aplicarCoordenadas(letrasCrudas, anchoPantalla, ModoTeclado.LETRAS, true);
            cacheCalculado.put(ModoTeclado.LETRAS, letrasCrudas);
        }

        matrizActual = cacheCalculado.computeIfAbsent(modoActual, modo -> {
            List<List<Tecla>> filas = parsearXmlParaModo(modo);
            aplicarCoordenadas(filas, anchoPantalla, modo, false);
            return filas;
        });
        
        altoTotalTeclado = calcularAltoTotalReal(matrizActual);
    }

    private void actualizarConfiguracionSiCambio() {
        // 1. Detectar si el teléfono está en vertical u horizontal
        int orientacion = contexto.getResources().getConfiguration().orientation;
        boolean esHorizontalActual = (orientacion == android.content.res.Configuration.ORIENTATION_LANDSCAPE);

        // 2. Leer el porcentaje correcto según la orientación
        int nuevoPorcentaje = esHorizontalActual ? 
                repositorioConfig.leerAlturaTecladoHorizontal() : 
                repositorioConfig.leerAlturaTeclado();
                
        boolean nuevaBarra = repositorioConfig.leerMostrarBarra();

        // 3. Calcular los píxeles reales usando los DP base
        float densidad = contexto.getResources().getDisplayMetrics().density;
        int basePx = Math.round(gestorTema.obtenerTemaActivo().getAlturaFilaBaseDp() * densidad);

        // CORRECTO (100f con f)
        int nuevaAlturaFila = Math.round(basePx * (nuevoPorcentaje / 100f));

        // 4. Si algo cambió (altura, barra, o se giró la pantalla), reconstruimos el teclado
        if (nuevaAlturaFila != altoFilaBase || nuevaBarra != mostrarBarraBase || esHorizontalActual != esHorizontalCache) {
            altoFilaBase = nuevaAlturaFila;
            mostrarBarraBase = nuevaBarra;
            esHorizontalCache = esHorizontalActual;
            invalidarCache();
        }
    }


    private List<List<Tecla>> parsearXmlParaModo(ModoTeclado modo) {
        boolean necesitaBarra = mostrarBarraBase
                && modo != ModoTeclado.PORTAPAPELES
                && modo != ModoTeclado.EMOJIS;
        List<List<Tecla>> todasLasFilas = new ArrayList<>();

        if (necesitaBarra) {
            String xmlBarra = "barra_universal_" + estadoTeclado.obtenerPaginaBarra();
            List<List<Tecla>> filasBarra = LectorXML.parsear(contexto, xmlBarra);
            for (List<Tecla> fila : filasBarra) {
                for (Tecla t : fila) t.setEstiloTransparente(true);
            }
            todasLasFilas.addAll(filasBarra);
        }

        if (!modo.archivoXml.isEmpty()) {
            todasLasFilas.addAll(LectorXML.parsear(contexto, modo.archivoXml));
        }

        return todasLasFilas;
    }

    private void aplicarCoordenadas(List<List<Tecla>> filas, int anchoPantalla, ModoTeclado modo, boolean esModoPrincipal) {
        float sumaMultiplicadores = 0f;
        for (List<Tecla> fila : filas) {
            if (!fila.isEmpty()) sumaMultiplicadores += fila.get(0).obtenerMultiplicadorAlto();
        }

        if (sumaMultiplicadores == 0f) return;
        int altoNatural = Math.round(altoFilaBase * sumaMultiplicadores);
        
        int altoTotalAsignado = altoNatural;
        if (esModoPrincipal) {
            altoReferencia = altoNatural;
        } else if (altoReferencia > 0) {
            if (modo != ModoTeclado.PORTAPAPELES) {
                altoTotalAsignado = altoReferencia;
            }
        }

        int posY = 0;
        for (List<Tecla> fila : filas) {
            if (fila.isEmpty()) continue;
            float multiplicador = fila.get(0).obtenerMultiplicadorAlto();
            int altoFila = Math.round(altoTotalAsignado * (multiplicador / sumaMultiplicadores));
            
            float totalPesos = 0f;
            for (Tecla p : fila) totalPesos += p.obtenerPeso();
            float anchoUnidad = (float) anchoPantalla / totalPesos;
            
            int posX = 0;
            for (int i = 0; i < fila.size(); i++) {
                Tecla t = fila.get(i);
                int ancho = (i == fila.size() - 1) ? (anchoPantalla - posX) : Math.round(anchoUnidad * t.obtenerPeso());
                t.aplicarGeometria(posX, posY, ancho, altoFila);
                posX += ancho;
            }
            posY += altoFila;
        }
    }

    private int calcularAltoTotalReal(List<List<Tecla>> filas) {
        int alto = 0;
        for (List<Tecla> fila : filas) {
            if (!fila.isEmpty()) alto += fila.get(0).obtenerAlto();
        }
        
        return alto;
    }

    public void invalidarCache() {
        cacheCalculado.clear();
        altoReferencia = 0;
    }
    private int calcularAltoDesdeFilas(List<List<Tecla>> filas) {
        float suma = 0f;
        for (List<Tecla> fila : filas) {
            if (!fila.isEmpty()) suma += fila.get(0).obtenerMultiplicadorAlto();
        }
        return suma == 0f ? 0 : Math.round(altoFilaBase * suma);
    }

    public List<List<Tecla>> obtenerMatriz() { return matrizActual; }
    public int[] calcularRangoFilas(int filaDesde, int filaHasta) {
        int limiteInferior = (filaDesde == -1) ? 0 : Math.max(filaDesde, 0);
        int limiteSuperior = (filaHasta == -1) ? matrizActual.size() : Math.min(filaHasta + 1, matrizActual.size());
        return new int[]{limiteInferior, limiteSuperior};
    }
    public int obtenerAltoTotal() { return altoTotalTeclado; }
    public int obtenerAltoReferencia() { return altoReferencia > 0 ? altoReferencia : altoTotalTeclado; }
    public boolean isMostrarBarra() { return mostrarBarraBase; }
}