package com.ncy.interfaz.teclas;

import com.ncy.R;
import com.ncy.utilidades.Constantes;

public class ResolvedorIconoIme {

    public int resolver(int iconoResId) {
        return switch (iconoResId) {
            case Constantes.ICONO_IME_SEARCH -> R.drawable.ic_search;
            case Constantes.ICONO_IME_SEND   -> R.drawable.ic_send;
            case Constantes.ICONO_IME_NEXT   -> R.drawable.ic_next;
            case Constantes.ICONO_IME_DONE   -> R.drawable.ic_done;
            case Constantes.ICONO_IME_GO     -> R.drawable.ic_go;
            default                          -> iconoResId;
        };
    }
}