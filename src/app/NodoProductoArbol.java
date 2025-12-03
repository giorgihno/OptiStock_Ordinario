//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

/**
 * TEMA – ÁRBOLES BINARIOS
 * Nodo para un Árbol Binario de Búsqueda (ABB) que organiza los productos
 * por su id. Se usa para:
 *  - mantener los productos ordenados por id
 *  - permitir búsquedas y recorridos más eficientes que un recorrido lineal
 */
public class NodoProductoArbol {

    // id del producto (posición en el arreglo de productos)
    public int productoId;

    // enlaces a hijos izquierdo y derecho (estructura jerárquica de árbol)
    public NodoProductoArbol izquierdo;
    public NodoProductoArbol derecho;

    public NodoProductoArbol(int productoId) {
        this.productoId = productoId;
    }
}
