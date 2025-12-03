//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMAS 3.1–3.3 – PILAS
 * Implementación de pila usando LISTA enlazada.
 */
public class PilaConLista {
    /** Nodo interno de la pila. */
    private static class Nodo { int valor; Nodo siguiente; Nodo(int v){valor=v;} }

    private Nodo tope; // Referencia al nodo del tope

    public void apilar(int valor) {
        Nodo nuevo = new Nodo(valor);
        nuevo.siguiente = tope;
        tope = nuevo;
    }

    public boolean desapilar(IntRef salida) {
        if (tope == null) return false;
        salida.valor = tope.valor;
        tope = tope.siguiente;
        return true;
    }

    public boolean estaVacia() { return tope == null; }
}
