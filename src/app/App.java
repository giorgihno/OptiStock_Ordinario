// Jorge Arauz, Tiareth Estrada, Jorge Zapata
package app;

import java.util.Scanner;

/**
 * Clase principal de OptiStock.
 * Desde aquí se prueban todas las estructuras:
 *  - Arreglos, listas, pilas y colas (opciones 1–7)
 *  - Árbol Binario de Búsqueda de productos (opción 8)
 *  - Grafo de sucursales (opción 9)
 */
public class App {
    public static void main(String[] args) {
        InventarioBasico inventario = new InventarioBasico();
        inventario.cargarDatosDemo();

        Scanner entrada = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== OPTISTOCK =====");
            System.out.println("1) Ver matriz de stock");
            System.out.println("2) Vender");
            System.out.println("3) Reabastecer");
            System.out.println("4) Transferir entre sucursales");
            System.out.println("5) Ver bajo stock y colas");
            System.out.println("6) Agregar solicitud de traslado");
            System.out.println("7) Ver historial y traslados");
            System.out.println("8) Ver productos en orden (Árbol Binario de Búsqueda)");
            System.out.println("9) Ruta más corta entre sucursales (Grafo de sucursales)");
            System.out.println("0) Salir");
            System.out.print("> ");

            if (!entrada.hasNextInt()) break;
            int opcion = entrada.nextInt();
            if (opcion == 0) break;

            try {
                switch (opcion) {
                    case 1 -> {
                        // Arreglos 2D: matriz de stock
                        inventario.imprimirMatrizStock();
                    }

                    case 2 -> {
                        System.out.print("Sucursal: "); int sucursalId = entrada.nextInt();
                        System.out.print("Producto: "); int productoId = entrada.nextInt();
                        System.out.print("Cantidad: "); int cantidad = entrada.nextInt();
                        if (!inventario.vender(sucursalId, productoId, cantidad))
                            System.out.println("No hay suficiente stock o producto inválido.");
                    }

                    case 3 -> {
                        System.out.print("Sucursal: "); int sucursalId = entrada.nextInt();
                        System.out.print("Producto: "); int productoId = entrada.nextInt();
                        System.out.print("Cantidad: "); int cantidad = entrada.nextInt();
                        inventario.reabastecer(sucursalId, productoId, cantidad);
                    }

                    case 4 -> {
                        System.out.print("De sucursal: "); int origenId = entrada.nextInt();
                        System.out.print("A sucursal: "); int destinoId = entrada.nextInt();
                        System.out.print("Producto: "); int productoId = entrada.nextInt();
                        System.out.print("Cantidad: "); int cantidad = entrada.nextInt();
                        if (!inventario.transferir(origenId, destinoId, productoId, cantidad))
                            System.out.println("No alcanza el stock para transferir o producto inválido.");
                    }

                    case 5 -> {
                        // Lista circular + colas
                        inventario.imprimirProductosEnBajoStock();
                        inventario.imprimirColasDeCompra();
                    }

                    case 6 -> {
                        // Lista doblemente ligada de solicitudes de traslado
                        System.out.print("Producto: "); int productoId = entrada.nextInt();
                        System.out.print("De sucursal: "); int origenId = entrada.nextInt();
                        System.out.print("A sucursal: "); int destinoId = entrada.nextInt();
                        System.out.print("Cantidad: "); int cantidad = entrada.nextInt();
                        inventario.agregarSolicitudTraslado(productoId, origenId, destinoId, cantidad);
                    }

                    case 7 -> {
                        // Lista simple (historial) + lista doble (traslados)
                        inventario.imprimirHistorial(20);
                        inventario.imprimirSolicitudesTraslado();
                    }

                    case 8 -> {
                        // Árbol Binario de Búsqueda: recorrido inorden de productos
                        inventario.imprimirProductosEnOrdenPorArbol();
                    }

                    case 9 -> {
                        // Grafo: ruta más corta entre sucursales
                        System.out.println("Sucursales disponibles (id): 0=CDMX, 1=GDL, 2=MTY");
                        System.out.print("Sucursal origen (id): "); int origenId = entrada.nextInt();
                        System.out.print("Sucursal destino (id): "); int destinoId = entrada.nextInt();
                        inventario.mostrarRutaMasCortaEntreSucursales(origenId, destinoId);
                    }

                    default -> System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                System.out.println("Entrada inválida.");
                entrada.nextLine(); // limpia buffer
            }
        }
    }
}

