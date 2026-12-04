package com.ncy.interfaz.teclas;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import com.ncy.estado.EstadoTeclado;
import com.ncy.modelo.*;
import com.ncy.utilidades.Constantes;
import com.ncy.utilidades.TemaVisual;
import com.ncy.utilidades.KeyLabelProvider;
import com.ncy.utilidades.AndroidKeyLabelProvider;

import java.util.WeakHashMap;
import java.util.Map;

public class GestorAparienciaTecla {

    private final Map<Tecla, InfoVisual> cacheNormal = new WeakHashMap<>();
    private final Map<Tecla, InfoVisual> cacheEspecial = new WeakHashMap<>(); 
    private final KeyLabelProvider provider;

    public GestorAparienciaTecla(Context contexto) {
        this.provider = new AndroidKeyLabelProvider(contexto);
    }

    public void limpiarCache() {
        cacheNormal.clear();
        cacheEspecial.clear();
    }


    public InfoVisual obtenerInfoVisual(Tecla tecla, EstadoTeclado estado, TemaVisual tema) {
        if (tecla instanceof TeclaCaracter tc) {
            boolean shiftActivo = estado != null && estado.isModificadorActivo(Constantes.CODIGO_SHIFT);
            Map<Tecla, InfoVisual> cache = shiftActivo ? cacheEspecial : cacheNormal;
            InfoVisual info = cache.get(tc);
            if (info == null) {
                String texto = com.ncy.utilidades.Mayusculas.aplicar(tc.obtenerEtiqueta(), shiftActivo);
                info = InfoVisual.of(tema.getColorTeclaNormal(), texto, false, tc.obtenerIconoResId());
                cache.put(tc, info);
            }
            return info;



        } else if (tecla instanceof TeclaModificador tm) {
            boolean encendido = estado != null && estado.isModificadorActivo(tm.obtenerCodigo());
            
            // Ya no usamos colorAcento, solo el color de tecla activa normal o inactiva
            int colorFondo = encendido ? tema.getColorTeclaModActivo() : tema.getColorTeclaAccion();
            int colorTexto = encendido ? tema.getColorTextoModActivo() : tema.getColorTextoModApagado();
            
            return new InfoVisual(colorFondo, tm.obtenerEtiqueta(), encendido, tm.obtenerIconoResId(), null, colorTexto);
        
        
        } else if (tecla instanceof TeclaAccion ta) {
            boolean esEnterDinamico = ta.obtenerCodigo() == Constantes.CODIGO_ENTER && estado != null && 
                                      !estado.isMultilinea() && !estado.isNoEnterAction() && 
                                      estado.obtenerAccionIme() != EditorInfo.IME_ACTION_NONE && 
                                      estado.obtenerAccionIme() != EditorInfo.IME_ACTION_UNSPECIFIED;
                                      
            // Usamos un caché separado (cacheEspecial) para el Enter dinámico para no pisar el Enter normal
            Map<Tecla, InfoVisual> cache = esEnterDinamico ? cacheEspecial : cacheNormal;
            InfoVisual info = cache.get(ta);
            
            if (info == null) {
                if (esEnterDinamico) {
                    info = resolverEnterDinamico(estado.obtenerAccionIme(), tema, ta.obtenerIconoResId());
                } else {
                    info = InfoVisual.of(ta.obtenerCodigo() == Constantes.CODIGO_ENTER ? tema.getColorTeclaEnter() : tema.getColorTeclaAccion(), 
                                         ta.obtenerEtiqueta(), ta.obtenerEtiqueta().length() > 3, ta.obtenerIconoResId());
                }
                cache.put(ta, info);
            }
            return info;
        }

        return InfoVisual.of(tema.getColorTeclaNormal(), "", false, 0);
    }


    private InfoVisual resolverEnterDinamico(int accion, TemaVisual tema, int iconoResId) {
        int color = tema.getColorTeclaEnter();
        return switch (accion) {
            case EditorInfo.IME_ACTION_SEARCH -> InfoVisual.of(color, provider.obtenerEtiqueta("ime_search", "Buscar"), true, Constantes.ICONO_IME_SEARCH);
            case EditorInfo.IME_ACTION_SEND   -> InfoVisual.of(color, provider.obtenerEtiqueta("ime_send", "Env."),   true, Constantes.ICONO_IME_SEND);
            case EditorInfo.IME_ACTION_NEXT   -> InfoVisual.of(color, provider.obtenerEtiqueta("ime_next", "Sig."),   true, Constantes.ICONO_IME_NEXT);
            case EditorInfo.IME_ACTION_DONE   -> InfoVisual.of(color, provider.obtenerEtiqueta("ime_done", "Listo"),  true, Constantes.ICONO_IME_DONE);
            case EditorInfo.IME_ACTION_GO     -> InfoVisual.of(color, provider.obtenerEtiqueta("ime_go", "Ir"),     true, Constantes.ICONO_IME_GO);
            default                           -> InfoVisual.of(color, provider.obtenerEtiqueta("key_enter", "↵"),      false, iconoResId);
        };
    }
}