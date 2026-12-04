package com.ncy.datos;

import com.ncy.utilidades.Constantes;
import com.ncy.utilidades.ListaMRU;
import java.util.List;

public class HistorialPortapapeles {

    private final ListaMRU<String> temporales = new ListaMRU<>(Constantes.MAX_TEMPORALES);
    private final ListaMRU<String> fijados    = new ListaMRU<>(Constantes.MAX_FIJADOS);
    
    public void cargar(List<String> temps, List<String> fijos) {
        temporales.cargar(temps);
        fijados.cargar(fijos);
    }

    public boolean agregar(String texto) {
        if (texto == null || texto.trim().isEmpty()) return false;
        if (fijados.contiene(texto)) return false;
        
        return temporales.agregar(texto);
    }

    public boolean fijar(int indice) {
        String texto = temporales.remover(indice);
        if (texto != null) {
            // Internamente lo agrega al principio y recorta si es necesario
            fijados.agregar(texto);
            return true;
        }
        return false;
    }

    public boolean eliminarFijado(int indice) {
        return fijados.remover(indice) != null;
    }

    public boolean limpiarTemporales() {
        if (temporales.isEmpty()) return false;
        temporales.limpiar();
        return true;
    }

    public List<String> obtenerTemporales() {
        return temporales.obtenerTodos();
    }

    public List<String> obtenerFijados() {
        return fijados.obtenerTodos();
    }

    public boolean limpiarTodo() {
        if (temporales.isEmpty() && fijados.isEmpty()) return false;
        temporales.limpiar();
        fijados.limpiar();
        return true;
    }

    public boolean limpiarFijados() {
        if (fijados.isEmpty()) return false;
        fijados.limpiar();
        return true;
    }
}