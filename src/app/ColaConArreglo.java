//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMAS 3.4–3.6 – COLAS
 * Implementación de cola con ARREGLO (buffer circular).
 */
public class ColaConArreglo {
    private static final int CAPACIDAD = 100;      // Tamaño fijo
    private final int[] datos = new int[CAPACIDAD];// TEMA 1.1 Arreglo 1D
    private int frente = 0;                        // Índice del frente
    private int finalCola = 0;                     // Índice del final
    private int cantidad = 0;                      // Elementos en la cola

    // Inserta al FINAL de la cola
    public boolean encolar(int valor) {
        if (cantidad == CAPACIDAD) return false;   // cola llena
        datos[finalCola] = valor;
        finalCola = (finalCola + 1) % CAPACIDAD;
        cantidad++;
        return true;
    }

    // Extrae del FRENTE de la cola y devuelve por referencia
    public boolean desencolar(IntRef salida) {
        if (cantidad == 0) return false;           // cola vacía
        salida.valor = datos[frente];
        frente = (frente + 1) % CAPACIDAD;
        cantidad--;
        return true;
    }

    public boolean estaVacia() { return cantidad == 0; }
}
