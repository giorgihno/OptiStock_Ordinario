//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMAS 3.1–3.3 – PILAS
 * Implementación de pila usando ARREGLO (1D).
 */
public class PilaConArreglo {
    private static final int CAPACIDAD = 100; // Tamaño fijo
    private final int[] datos = new int[CAPACIDAD]; // TEMA 1.1 Arreglo 1D
    private int indiceTope = -1; // -1 = vacía

    // Inserta un elemento en la pila. 
    public boolean apilar(int valor) {
        if (indiceTope + 1 >= CAPACIDAD) return false; // overflow
        datos[++indiceTope] = valor;
        return true;
    }

    // Saca un elemento de la pila y lo devuelve por referencia. 
    public boolean desapilar(IntRef salida) {
        if (indiceTope < 0) return false; // underflow
        salida.valor = datos[indiceTope--];
        return true;
    }

    public boolean estaVacia() { return indiceTope < 0; }
}
