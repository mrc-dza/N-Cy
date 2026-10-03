package com.ncy.interfaz.emojis;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView; // <-- IMPORTANTE PARA EVITAR EL CRASH
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;

public class AdaptadorEmojis extends BaseAdapter {
    public static final int CELDA_DP = 44;
    public static final float TEXTO_SP = 26f;
    private final Context contexto;
    private List<String> emojis;

    public AdaptadorEmojis(Context contexto, List<String> emojis) {
        this.contexto = contexto;
        this.emojis = emojis;
    }

    public void actualizarDatos(List<String> nuevosEmojis) {
        this.emojis = nuevosEmojis;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return emojis.size();
    }

    @Override
    public String getItem(int position) {
        return emojis.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TextView txt;
        if (convertView == null) {
            txt = new TextView(contexto);
            int tamano = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 44, contexto.getResources().getDisplayMetrics());
            
            // CORRECCIÓN CRÍTICA: Se debe usar AbsListView.LayoutParams para evitar el ClassCastException
            txt.setLayoutParams(new AbsListView.LayoutParams(AbsListView.LayoutParams.MATCH_PARENT, tamano));
            
            txt.setGravity(Gravity.CENTER);
            txt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
            txt.setBackgroundResource(android.R.drawable.list_selector_background);
            txt.setFocusable(false);
            txt.setClickable(false); 
        } else {
            txt = (TextView) convertView;
        }

        txt.setText(emojis.get(position));
        return txt;
    }
}