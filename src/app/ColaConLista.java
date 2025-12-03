//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMAS 3.4–3.6 – COLAS
 * Implementación de cola con LISTA enlazada.
 */
public class ColaConLista {
    /** Nodo interno de la cola. */
    private static class Nodo { int valor; Nodo siguiente; Nodo(int v){valor=v;} }

    private Nodo frente;   // Primer elemento (sale primero)
    private Nodo fin;      // Último elemento (entra al final)

    public void encolar(int valor) {
        Nodo nuevo = new Nodo(valor);
        if (fin == null) { frente = fin = nuevo; }
        else { fin.siguiente = nuevo; fin = nuevo; }
    }

    public boolean desencolar(IntRef salida) {
        if (frente == null) return false;
        salida.valor = frente.valor;
        frente = frente.siguiente;
        if (frente == null) fin = null; // se vació
        return true;
    }

    public boolean estaVacia() { return frente == null; }
}
