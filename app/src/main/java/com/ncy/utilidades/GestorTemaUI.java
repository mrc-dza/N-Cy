package com.ncy.utilidades;

import android.content.Context;
import android.content.res.Configuration;
import com.ncy.datos.RepositorioConfiguracion;

public class GestorTemaUI extends GestorTemaBase<TemaVisualUI> {

    private final RepositorioConfiguracion repositorio;
    private final Context contexto;

    public GestorTemaUI(Context contexto, RepositorioConfiguracion repo) {
        super(repo);
        this.contexto = contexto;
        this.repositorio = repo;
    }

    @Override
    protected void configurarTemas() {
        temas.put("oscuro", new TemaOscuroUI());
        temas.put("claro", new TemaClaroUI());
    }

    @Override
    protected String leerIdGuardado(RepositorioConfiguracion repo) {
        return repo.leerIdTemaUI();
    }

    @Override
    protected void guardarId(RepositorioConfiguracion repo, String id) {
        repo.guardarIdTemaUI(id);
    }

    @Override
    protected String getIdDefecto() {
        return "oscuro";
    }

    @Override
    public TemaVisualUI obtenerTemaActivo() {
        int uiMode = contexto.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (uiMode == Configuration.UI_MODE_NIGHT_YES) {
            return temas.get("oscuro");
        } else {
            return temas.get("claro");
        }
    }

    @Override
    public boolean esOscuro() {
        return obtenerTemaActivo().getNombre().equals("oscuro");
    }
}