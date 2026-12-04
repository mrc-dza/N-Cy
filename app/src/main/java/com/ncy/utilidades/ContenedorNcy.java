package com.ncy.utilidades;

import android.content.ClipboardManager;
import android.content.Context;
import android.inputmethodservice.InputMethodService;

import android.view.inputmethod.InputConnection;
import java.util.function.Supplier;

import com.ncy.AppServicios;
import com.ncy.datos.DatosEmoji;
import com.ncy.datos.RepositorioConfiguracion;
import com.ncy.estado.EstadoTeclado;
import com.ncy.manejadores.EscuchadorPortapapelesSistema;
import com.ncy.manejadores.GestorEmojisRecientes;
import com.ncy.manejadores.GestorPortapapeles;
import com.ncy.manejadores.ManejadorEntrada;
import com.ncy.manejadores.ManejadorPortapapeles;

public class ContenedorNcy {
    
    private EstadoTeclado estadoTeclado;
    private GestorPortapapeles gestorPortapapeles;
    private EscuchadorPortapapelesSistema escuchadorPortapapeles;
    private ManejadorPortapapeles manejadorPortapapeles;
    private ManejadorEntrada manejadorEntrada;
    private GestorEmojisRecientes gestorEmojisRecientes;
    private final Supplier<InputConnection> proveedorConexion;

    private final InputMethodService servicio;


    public ContenedorNcy(InputMethodService servicio) {
        this.servicio = servicio;
        this.proveedorConexion = () -> servicio.getCurrentInputConnection();
        AppServicios.init(servicio);
        new Thread(() -> DatosEmoji.inicializar(servicio), "ncy-emojis").start(); 
        obtenerEscuchadorPortapapeles();
    }


    public GestorEmojisRecientes obtenerGestorEmojisRecientes() {
        if (gestorEmojisRecientes == null) gestorEmojisRecientes = new GestorEmojisRecientes(servicio);
        return gestorEmojisRecientes;
    }

    public RepositorioConfiguracion obtenerRepositorioConfig() {
        return AppServicios.getRepositorio();
    }

    public GestorTema obtenerGestorTema() {
        return AppServicios.getGestorTema();
    }

    public EstadoTeclado obtenerEstadoTeclado() {
        if (estadoTeclado == null) estadoTeclado = new EstadoTeclado();
        return estadoTeclado;
    }

    public GestorPortapapeles obtenerGestorPortapapeles() {
        if (gestorPortapapeles == null) gestorPortapapeles = new GestorPortapapeles(servicio);
        return gestorPortapapeles;
    }

    public EscuchadorPortapapelesSistema obtenerEscuchadorPortapapeles() {
        if (escuchadorPortapapeles == null) {
            escuchadorPortapapeles = new EscuchadorPortapapelesSistema(servicio, obtenerGestorPortapapeles());
        }
        return escuchadorPortapapeles;
    }

    public ManejadorPortapapeles obtenerManejadorPortapapeles() {
        if (manejadorPortapapeles == null) {
            ClipboardManager clipboard = (ClipboardManager) servicio.getSystemService(Context.CLIPBOARD_SERVICE);
            manejadorPortapapeles = new ManejadorPortapapeles(servicio, obtenerGestorPortapapeles(), clipboard, proveedorConexion);
        }
        return manejadorPortapapeles;
    }

    public ManejadorEntrada obtenerManejadorEntrada() {
        if (manejadorEntrada == null) {
            manejadorEntrada = new ManejadorEntrada(servicio, obtenerEstadoTeclado(), obtenerManejadorPortapapeles(),  obtenerRepositorioConfig(), proveedorConexion);
        }
        return manejadorEntrada;
    }

    public void destruir() {
        if (escuchadorPortapapeles != null) escuchadorPortapapeles.destruir();
        if (gestorPortapapeles != null) gestorPortapapeles.destruir();
    }
}