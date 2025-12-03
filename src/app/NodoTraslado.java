//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMA 2.3 – LISTAS DOBLES
 * Solicitud de traslado entre sucursales en lista doblemente ligada.
 */
public class NodoTraslado {
    public int productoId;
    public int sucursalOrigenId;
    public int sucursalDestinoId;
    public int cantidad;

    public NodoTraslado anterior;
    public NodoTraslado siguiente;

    public NodoTraslado(int productoId, int sucOrigen, int sucDestino, int cantidad) {
        this.productoId = productoId;
        this.sucursalOrigenId = sucOrigen;
        this.sucursalDestinoId = sucDestino;
        this.cantidad = cantidad;
    }
}
