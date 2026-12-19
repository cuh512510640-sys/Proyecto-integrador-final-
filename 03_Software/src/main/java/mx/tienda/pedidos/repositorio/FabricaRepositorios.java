package mx.tienda.pedidos.repositorio;

/**
 * Patrón Abstract Factory.
 *
 * Problema: los tres repositorios (productos, clientes, pedidos) deben ser
 * de la misma "familia": todos en SQLite cuando la app corre normalmente,
 * o todos en memoria para pruebas y para el modo demo. Mezclarlos daría
 * datos inconsistentes.
 *
 * Solución: una fábrica abstracta crea la familia completa. Los servicios
 * reciben la fábrica y nunca saben qué implementación usan.
 */
public interface FabricaRepositorios {

    ProductoRepositorio productos();

    ClienteRepositorio clientes();

    PedidoRepositorio pedidos();
}
