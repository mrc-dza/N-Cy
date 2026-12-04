package com.ncy.utilidades;

import java.util.ArrayList;
import java.util.List;

public class ListaMRU<T> {
    private final List<T> elementos;
    private final int limite;

    public ListaMRU(int limite) {
        this.elementos = new ArrayList<>();
        this.limite = limite;
    }

    public boolean agregar(T item) {
        if (item == null) return false;
        
        // Optimización: Si ya es el primero, no hacemos nada
        if (!elementos.isEmpty() && elementos.get(0).equals(item)) return false;

        elementos.remove(item);
        elementos.add(0, item);
        
        if (elementos.size() > limite) {
            elementos.remove(elementos.size() - 1);
        }
        return true;
    }

    public List<T> obtenerTodos() {
        return new ArrayList<>(elementos);
    }

    public void cargar(List<T> iniciales) {
        elementos.clear();
        if (iniciales != null) {
            for (T item : iniciales) {
                // Previene que se carguen más elementos del límite al iniciar
                if (elementos.size() < limite && item != null) {
                    elementos.add(item);
                }
            }
        }
    }
    
    public void limpiar() {
        elementos.clear();
    }
    
    public boolean isEmpty() {
        return elementos.isEmpty();
    }
    
    public T remover(int indice) {
        if (indice >= 0 && indice < elementos.size()) {
            return elementos.remove(indice);
        }
        return null;
    }
    
    public boolean contiene(T item) {
        return elementos.contains(item);
    }
}