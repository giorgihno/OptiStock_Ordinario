//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMA 1.3 – ESTRUCTURAS
 * Datos básicos de una sucursal.
 */
public class Sucursal {
    public int id;           // 0..N-1
    public String nombre;    // Ej: "CDMX", "GDL"

    public Sucursal(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
}
