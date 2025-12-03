//Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

import java.util.Arrays;
import java.util.Stack;   // Se usa para reconstruir rutas en el grafo 

/**
 * Temas que se cubre:
 *  - 1.1 Arreglos 1D/2D  (arreglos y matriz stock)
 *  - 1.3 Estructuras     (Producto, Sucursal)
 *  - 2.1/2.2/2.3         (listas simple, circular, doble)
 *  - 3.1–3.3 Pilas       (arreglo y lista)
 *  - 3.4–3.6 Colas       (arreglo y lista)
 *  - 4 Árboles         (Árbol Binario de Búsqueda de productos)
 *  - 5 Grafos          (Grafo de sucursales)
 */
public class InventarioBasico {

    // Parámetros de tamaño 
    public final int TOTAL_SUCURSALES = 3;
    public final int TOTAL_PRODUCTOS  = 4;

    // Catálogo de productos y lista de sucursales (arreglos 1D)  – TEMA 1.1
    public Producto[] productos   = new Producto[TOTAL_PRODUCTOS];
    public Sucursal[] sucursales  = new Sucursal[TOTAL_SUCURSALES];

    // Matriz de stock: [sucursal][producto]  – TEMA 1.1 (2D)
    public int[][] stockPorSucursalYProducto =
            new int[TOTAL_SUCURSALES][TOTAL_PRODUCTOS];

    // Estructuras dinámicas: listas
    public NodoTransaccion cabezaHistorial;              // lista simple – 2.1
    public NodoTraslado trasladoInicio, trasladoFin;     // lista doble – 2.3
    public NodoBajoStock bajoStockAnillo;                // lista circular – 2.2

    // Pilas y colas en dos sabores (comparación) – TEMA 3
    public PilaConArreglo pilaIdsConArreglo = new PilaConArreglo(); 
    public PilaConLista   pilaIdsConLista   = new PilaConLista();  
    public ColaConArreglo colaComprasConArreglo = new ColaConArreglo();
    public ColaConLista   colaComprasConLista   = new ColaConLista();   

    // TEMA – ÁRBOL BINARIO DE BÚSQUEDA (ABB) DE PRODUCTOS
    // Se usa para organizar los productos por id y validar/buscar
    // de forma jerárquica sin recorrer linealmente todo el arreglo.
    private NodoProductoArbol raizProductos;

    // TEMA – GRAFO DE SUCURSALES (Matriz de adyacencia)
    // Cada sucursal es un vértice y las distancias en km son los
    // pesos de las aristas.
    private int[][] matrizDistanciasSucursales;
    private static final int INF = 999_999; // valor grande para "sin conexión"


    // Carga de datos de ejemplo 
    public void cargarDatosDemo() {
        // Productos (id, nombre, nivel de reorden)
        productos[0] = new Producto(0, "Agua 600ml", 15);
        productos[1] = new Producto(1, "Pasta Dental", 10);
        productos[2] = new Producto(2, "Galletas", 12);
        productos[3] = new Producto(3, "Arroz 1kg", 20);

        // Sucursales
        sucursales[0] = new Sucursal(0, "CDMX");
        sucursales[1] = new Sucursal(1, "GDL");
        sucursales[2] = new Sucursal(2, "MTY");

        // Inicializa todo el stock en 10 (arreglo bidimensional / matriz)
        for (int i = 0; i < TOTAL_SUCURSALES; i++) {
            Arrays.fill(stockPorSucursalYProducto[i], 10);
        }

        // CONSTRUCCIÓN DEL ÁRBOL BINARIO DE PRODUCTOS (ABB)
        // Insertamos cada producto en el árbol usando su id.
        // Esto crea un ABB sobre el arreglo productos[].
        raizProductos = null;
        for (int i = 0; i < TOTAL_PRODUCTOS; i++) {
            raizProductos = insertarProductoEnArbol(raizProductos, productos[i].id);
        }

        // CONSTRUCCIÓN DEL GRAFO DE SUCURSALES
        // Inicializa la matriz de adyacencia con distancias de ejemplo.
        inicializarGrafoSucursalesDemo();
    }

    // Utilidades de listas/pilas/colas 
    
    // Inserta un texto al inicio del historial (lista simple) y guarda id en pilas.
    private void registrarEnHistorial(String descripcion) {
        // Inserción al inicio de la lista simple (2.1)
        NodoTransaccion nuevo = new NodoTransaccion(descripcion);
        nuevo.siguiente = cabezaHistorial;
        cabezaHistorial = nuevo;

        // Guardamos un identificador “sencillo” en ambas pilas
        int id = descripcion.hashCode(); // solo para demostrar push
        pilaIdsConArreglo.apilar(id);
        pilaIdsConLista.apilar(id);
    }

    // Agrega producto al anillo de bajo stock (lista circular 2.2).
    private void anilloAgregarProducto(int productoId) {
        NodoBajoStock nuevo = new NodoBajoStock(productoId);
        if (bajoStockAnillo == null) {
            bajoStockAnillo = nuevo;             // primer nodo
            nuevo.siguiente = nuevo;             // se apunta a sí mismo
        } else {
            // Inserta después del apuntado (implementación mínima)
            nuevo.siguiente = bajoStockAnillo.siguiente;
            bajoStockAnillo.siguiente = nuevo;
        }
    }

    // Quita producto del anillo de bajo stock si aparece. 
    private void anilloQuitarProducto(int productoId) {
        if (bajoStockAnillo == null) return;
        NodoBajoStock actual = bajoStockAnillo, anterior;
        do {
            anterior = actual;
            actual = actual.siguiente;
            if (actual.productoId == productoId) {
                anterior.siguiente = actual.siguiente;
                // Si quitamos el “puntero” principal, lo reacomodamos
                if (actual == bajoStockAnillo) {
                    bajoStockAnillo = (actual.siguiente == actual) ? null : actual.siguiente;
                }
                return;
            }
        } while (actual != bajoStockAnillo);
    }

    // Operaciones de inventario

    // Vende unidades: resta stock, registra historial y marca bajo stock si aplica
    public boolean vender(int sucursalId, int productoId, int cantidad) {
        // Validación usando el Árbol Binario de Búsqueda (ABB)
        if (!existeProductoEnArbol(productoId)) {
            System.out.println("ERROR: Producto con id " + productoId + " no existe (validado por ABB).");
            return false;
        }

        if (stockPorSucursalYProducto[sucursalId][productoId] < cantidad) return false;

        stockPorSucursalYProducto[sucursalId][productoId] -= cantidad;
        registrarEnHistorial("VENTA prod=" + productoId + " suc=" + sucursalId + " cant=" + cantidad);

        // Si queda por debajo o igual al nivel de reorden, agregar a colas y anillo
        if (stockPorSucursalYProducto[sucursalId][productoId] <= productos[productoId].nivelReorden) {
            colaComprasConArreglo.encolar(productoId);
            colaComprasConLista.encolar(productoId);
            anilloAgregarProducto(productoId);
        }
        return true;
    }

    // Reabastece unidades y quita del anillo si ya pasó el nivel de reorden.
    public void reabastecer(int sucursalId, int productoId, int cantidad) {
        // Validación usando el ABB
        if (!existeProductoEnArbol(productoId)) {
            System.out.println("ERROR: Producto con id " + productoId + " no existe (validado por ABB).");
            return;
        }

        stockPorSucursalYProducto[sucursalId][productoId] += cantidad;
        registrarEnHistorial("REABAST prod=" + productoId + " suc=" + sucursalId + " cant=" + cantidad);

        if (stockPorSucursalYProducto[sucursalId][productoId] > productos[productoId].nivelReorden) {
            anilloQuitarProducto(productoId);
        }
    }

    // Transfiere stock entre sucursales
    public boolean transferir(int sucursalOrigenId, int sucursalDestinoId, int productoId, int cantidad) {
        // Validación usando el ABB
        if (!existeProductoEnArbol(productoId)) {
            System.out.println("ERROR: Producto con id " + productoId + " no existe (validado por ABB).");
            return false;
        }

        if (stockPorSucursalYProducto[sucursalOrigenId][productoId] < cantidad) return false;

        stockPorSucursalYProducto[sucursalOrigenId][productoId] -= cantidad;
        stockPorSucursalYProducto[sucursalDestinoId][productoId] += cantidad;
        registrarEnHistorial("TRANSFER prod=" + productoId + " de=" + sucursalOrigenId + " a=" + sucursalDestinoId + " cant=" + cantidad);

        return true;
    }

    // Agrega una solicitud de traslado a la lista doble (al final)
    public void agregarSolicitudTraslado(int productoId, int sucursalOrigenId, int sucursalDestinoId, int cantidad) {
        NodoTraslado nuevo = new NodoTraslado(productoId, sucursalOrigenId, sucursalDestinoId, cantidad);
        if (trasladoInicio == null) { trasladoInicio = trasladoFin = nuevo; }
        else { trasladoFin.siguiente = nuevo; nuevo.anterior = trasladoFin; trasladoFin = nuevo; }
    }

    // Reportes por consola
    public void imprimirMatrizStock() {
        System.out.println("\nStock (sucursal x producto):");
        System.out.print("Suc/Prod ");
        for (int productoId = 0; productoId < TOTAL_PRODUCTOS; productoId++) {
            System.out.printf("%6s", "P" + productoId);
        }
        System.out.println();
        for (int sucursalId = 0; sucursalId < TOTAL_SUCURSALES; sucursalId++) {
            System.out.printf("%7s ", sucursales[sucursalId].nombre);
            for (int productoId = 0; productoId < TOTAL_PRODUCTOS; productoId++) {
                System.out.printf("%6d", stockPorSucursalYProducto[sucursalId][productoId]);
            }
            System.out.println();
        }
    }

    public void imprimirHistorial(int limite) {
        System.out.println("\nHistorial (lista simple):");
        NodoTransaccion actual = cabezaHistorial; int mostrados = 0;
        while (actual != null && mostrados < limite) {
            System.out.println("- " + actual.descripcion);
            actual = actual.siguiente; mostrados++;
        }
    }

    public void imprimirSolicitudesTraslado() {
        System.out.println("\nSolicitudes de traslado (lista doble):");
        for (NodoTraslado n = trasladoInicio; n != null; n = n.siguiente) {
            System.out.println("prod=" + n.productoId + " de=" + n.sucursalOrigenId + " a=" + n.sucursalDestinoId + " cant=" + n.cantidad);
        }
    }

    public void imprimirProductosEnBajoStock() {
        System.out.println("\nProductos en BAJO STOCK (lista circular):");
        if (bajoStockAnillo == null) { System.out.println("(vacío)"); return; }
        NodoBajoStock cursor = bajoStockAnillo.siguiente;
        do { 
            System.out.print("p" + cursor.productoId + " "); 
            cursor = cursor.siguiente; 
        } while (cursor != bajoStockAnillo.siguiente);
        System.out.println();
    }

    public void imprimirColasDeCompra() {
        System.out.println("\nColas de compra (mismo contenido, dos implementaciones):");
        IntRef tmp = new IntRef();

        System.out.print("Con arreglo: ");
        ColaConArreglo copiaArreglo = new ColaConArreglo();
        while (!colaComprasConArreglo.estaVacia()) { 
            colaComprasConArreglo.desencolar(tmp); 
            System.out.print("p"+tmp.valor+" "); 
            copiaArreglo.encolar(tmp.valor); 
        }
        while (!copiaArreglo.estaVacia()) { 
            copiaArreglo.desencolar(tmp); 
            colaComprasConArreglo.encolar(tmp.valor); 
        }
        System.out.println();

        System.out.print("Con lista:   ");
        ColaConLista copiaLista = new ColaConLista();
        while (!colaComprasConLista.estaVacia()) { 
            colaComprasConLista.desencolar(tmp); 
            System.out.print("p"+tmp.valor+" "); 
            copiaLista.encolar(tmp.valor); 
        }
        while (!copiaLista.estaVacia()) { 
            copiaLista.desencolar(tmp); 
            colaComprasConLista.encolar(tmp.valor); 
        }
        System.out.println();
    }

    //  ÁRBOL BINARIO DE PRODUCTOS (ABB)

    /**
     * Inserta un producto en el arbol binario de busqueda.
     * El criterio de orden es el id del producto.
     */
    private NodoProductoArbol insertarProductoEnArbol(NodoProductoArbol nodo, int productoId) {
        if (nodo == null) {
            return new NodoProductoArbol(productoId);
        }
        if (productoId < nodo.productoId) {
            nodo.izquierdo = insertarProductoEnArbol(nodo.izquierdo, productoId);
        } else if (productoId > nodo.productoId) {
            nodo.derecho = insertarProductoEnArbol(nodo.derecho, productoId);
        }
        // Si es igual, no se inserta de nuevo para evitar duplicados.
        return nodo;
    }

    /**
     * Búsqueda en el ABB para verificar si existe un producto con ese id.
     * Se usa como validación antes de operar sobre el arreglo de productos.
     */
    private boolean buscarProductoEnArbol(NodoProductoArbol nodo, int productoId) {
        if (nodo == null) return false;
        if (productoId == nodo.productoId) return true;
        if (productoId < nodo.productoId) return buscarProductoEnArbol(nodo.izquierdo, productoId);
        return buscarProductoEnArbol(nodo.derecho, productoId);
    }

    /**
     * Recorrido inorden del ABB.
     * Muestra los productos en orden creciente de id, usando la estructura de árbol.
     */
    private void inordenProductos(NodoProductoArbol nodo) {
        if (nodo == null) return;

        inordenProductos(nodo.izquierdo);

        Producto p = productos[nodo.productoId];
        System.out.println(
                "id=" + p.id +
                " | nombre=" + p.nombre +
                " | nivelReorden=" + p.nivelReorden
        );

        inordenProductos(nodo.derecho);
    }

    /**
     * Método público llamado desde el menú.
     * Justifica el uso del árbol mostrando un recorrido inorden completo.
     */
    public void imprimirProductosEnOrdenPorArbol() {
        System.out.println("\n=== Productos en orden (Árbol Binario de Búsqueda) ===");
        inordenProductos(raizProductos);
    }

    /**
     * Validación de producto usando el ABB.
     */
    public boolean existeProductoEnArbol(int productoId) {
        return buscarProductoEnArbol(raizProductos, productoId);
    }

    //  GRAFO DE SUCURSALES (MATRIZ DE ADYACENCIA)

    /**
     * Inicializa una matriz de adyacencia con distancias entre sucursales.
     * Cada sucursal es un vértice del grafo y la distancia es el peso de la arista.
     * Este grafo se usa para estimar rutas de traslado más baratas.
     */
    private void inicializarGrafoSucursalesDemo() {
        matrizDistanciasSucursales = new int[TOTAL_SUCURSALES][TOTAL_SUCURSALES];

        // Inicialización base: 0 en diagonal, INF en el resto
        for (int i = 0; i < TOTAL_SUCURSALES; i++) {
            for (int j = 0; j < TOTAL_SUCURSALES; j++) {
                if (i == j) {
                    matrizDistanciasSucursales[i][j] = 0;
                } else {
                    matrizDistanciasSucursales[i][j] = INF;
                }
            }
        }

        // Distancias de ejemplo en km (se pueden ajustar según el contexto)
        // 0: CDMX, 1: GDL, 2: MTY
        matrizDistanciasSucursales[0][1] = matrizDistanciasSucursales[1][0] = 500; // CDMX–GDL
        matrizDistanciasSucursales[0][2] = matrizDistanciasSucursales[2][0] = 900; // CDMX–MTY
        matrizDistanciasSucursales[1][2] = matrizDistanciasSucursales[2][1] = 700; // GDL–MTY
    }


    public void mostrarRutaMasCortaEntreSucursales(int origenId, int destinoId) {
        int n = TOTAL_SUCURSALES;
        boolean[] visitado = new boolean[n];
        int[] dist = new int[n];
        int[] previo = new int[n];

        for (int i = 0; i < n; i++) {
            dist[i] = INF;
            previo[i] = -1;
        }
        dist[origenId] = 0;

        // Dijkstra: selección del vértice con menor distancia provisional
        for (int k = 0; k < n; k++) {
            int u = -1;
            int mejor = INF;
            for (int i = 0; i < n; i++) {
                if (!visitado[i] && dist[i] < mejor) {
                    mejor = dist[i];
                    u = i;
                }
            }
            if (u == -1) break;
            visitado[u] = true;

            // Relajación de aristas desde u
            for (int v = 0; v < n; v++) {
                int peso = matrizDistanciasSucursales[u][v];
                if (peso == INF) continue;
                if (dist[u] + peso < dist[v]) {
                    dist[v] = dist[u] + peso;
                    previo[v] = u;
                }
            }
        }

        if (dist[destinoId] == INF) {
            System.out.println("No existe ruta entre esas sucursales en el grafo.");
            return;
        }

        // Reconstrucción del camino usando una pila (estructura LIFO)
        Stack<Integer> pila = new Stack<>();
        int actual = destinoId;
        while (actual != -1) {
            pila.push(actual);
            actual = previo[actual];
        }

        System.out.print("\n=== Ruta más corta entre sucursales (Grafo) ===\n");
        System.out.print("Camino: ");
        while (!pila.isEmpty()) {
            int id = pila.pop();
            System.out.print(sucursales[id].nombre);
            if (!pila.isEmpty()) System.out.print(" -> ");
        }
        System.out.println("\nDistancia total: " + dist[destinoId] + " km\n");
    }
}
