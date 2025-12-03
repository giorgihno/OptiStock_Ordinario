//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMA 2.1 – LISTAS SIMPLES
 * Nodo para historial de transacciones en lista simplemente ligada.
 */
public class NodoTransaccion {
    public String descripcion;        // Ej: "VENTA prod=0 suc=1 cant=3"
    public NodoTransaccion siguiente; // Enlace al siguiente nodo

    public NodoTransaccion(String descripcion) {
        this.descripcion = descripcion;
        this.siguiente = null;
    }
}
