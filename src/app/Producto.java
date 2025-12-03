//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMA 1.3 – ESTRUCTURAS (clases simples)
 * Representa un producto del catálogo.
 */
public class Producto {
    public int id;                // Identificador interno del producto
    public String nombre;         // Nombre visible
    public int nivelReorden;      // Punto mínimo para reabastecer

    public Producto(int id, String nombre, int nivelReorden) {
        this.id = id;
        this.nombre = nombre;
        this.nivelReorden = nivelReorden;
    }
}
