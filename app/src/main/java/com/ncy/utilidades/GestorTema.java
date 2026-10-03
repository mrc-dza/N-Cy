package com.ncy.utilidades;

import android.graphics.Color;
import com.ncy.datos.RepositorioConfiguracion;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GestorTema extends GestorTemaBase<TemaVisual> {

    private final List<OnTemaCambiadoListener> oyentes = new CopyOnWriteArrayList<>();
    private final RepositorioConfiguracion repositorio;

    public interface OnTemaCambiadoListener {
        void onTemaCambiado(TemaVisual nuevoTema);
    }

    public GestorTema(RepositorioConfiguracion repo) {
        super(repo);
        this.repositorio = repo;
    }

    @Override
    protected void configurarTemas() {
        // 1. TEMA OSCURO (Por defecto)
        temas.put("oscuro", new TemaVisualData.Builder().build());

        // 2. TEMA CLARO
        temas.put("claro", new TemaVisualData.Builder()
            .colorFondoGeneral(Color.rgb(210, 214, 222))
            .colorTeclaNormal(Color.rgb(250, 251, 253))
            .colorTeclaAccion(Color.rgb(185, 193, 205))
            .colorTeclaEnter(Color.rgb(30, 144, 255))
            .colorTeclaMacro(Color.rgb(76, 175, 80))
            .colorTeclaModActivo(Color.rgb(197, 202, 233))
            .colorTextoPrincipal(Color.rgb(15, 15, 15))
            .colorTextoEspecial(Color.rgb(48, 63, 159))
            .colorTextoModApagado(Color.rgb(80, 100, 115))
            .colorTextoModActivo(Color.rgb(48, 63, 159))
            .colorTextoVacio(Color.rgb(144, 164, 174))
            .colorAcento(Color.rgb(30, 144, 255))
            .colorGestoActivo(Color.rgb(255, 64, 129))
            .colorPresionNormal(Color.rgb(185, 185, 185))
            .colorPresionFijado(Color.rgb(160, 175, 185))
            .colorSeparador(Color.rgb(176, 190, 197))
            .colorTituloSeccion(Color.rgb(63, 81, 181))
            .colorIconoPin(Color.rgb(33, 150, 243))
            .colorIconoBorrar(Color.rgb(244, 67, 54))
            .radioEsquinasTecla(8f)
            .factorOscurecimiento(0.15f)
            .colorEtiquetaBarra(Color.rgb(79, 79, 83))
            .colorEtiquetaBarraPresionada(Color.rgb(63, 81, 181))
            .colorFondoBarra(Color.rgb(210, 214, 222))
            .separacionFilas(8f)
            .colorBordeTecla(Color.rgb(190, 195, 205))
            .anchoBordeTecla(0.8f)
            .alturaFilaBaseDp(50)
            .build());

        
    }

    @Override
    protected String leerIdGuardado(RepositorioConfiguracion repo) {
        return repo.leerIdTemaTeclado();
    }

    @Override
    protected void guardarId(RepositorioConfiguracion repo, String id) {
        repo.guardarIdTemaTeclado(id);
    }

    @Override
    protected String getIdDefecto() {
        return "oscuro";
    }

    public void cambiarTema(String idTema) {
        if (!temas.containsKey(idTema) || idTema.equals(idTemaActivo)) return;

        idTemaActivo = idTema;
        temaActivo = temas.get(idTema);
        guardarId(repositorio, idTema);

        notificarOyentes();
    }

    public void recargarDesdePreferencias() {
        String idGuardado = leerIdGuardado(repositorio);
        if (!idGuardado.equals(idTemaActivo) && temas.containsKey(idGuardado)) {
            idTemaActivo = idGuardado;
            temaActivo = temas.get(idGuardado);
            notificarOyentes();
        }
    }

    public void agregarOyente(OnTemaCambiadoListener oyente) {
        if (!oyentes.contains(oyente)) oyentes.add(oyente);
    }

    public void removerOyente(OnTemaCambiadoListener oyente) {
        oyentes.remove(oyente);
    }

    private void notificarOyentes() {
        for (OnTemaCambiadoListener oyente : oyentes) {
            oyente.onTemaCambiado(temaActivo);
        }
    }
}