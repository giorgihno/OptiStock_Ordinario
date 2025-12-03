//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMA 2.2 – LISTAS CIRCULARES
 * Anillo para marcar productos en bajo stock.
 */
public class NodoBajoStock {
    public int productoId;
    public NodoBajoStock siguiente; // Al iniciar se apunta a sí mismo

    public NodoBajoStock(int productoId) {
        this.productoId = productoId;
        this.siguiente = this;
    }
}
