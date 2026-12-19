package mx.tienda.pedidos;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.Pedido;
import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.sqlite.ConexionBD;
import mx.tienda.pedidos.servicio.CalculadoraTotales;
import mx.tienda.pedidos.servicio.CatalogoServicio;
import mx.tienda.pedidos.servicio.ClienteServicio;
import mx.tienda.pedidos.servicio.DatosDePrueba;
import mx.tienda.pedidos.servicio.PedidoServicio;
import mx.tienda.pedidos.servicio.ReporteVentas;
import mx.tienda.pedidos.ui.MenuConsola;

/**
 * Punto de entrada.
 *
 * Uso:
 *   java -jar sistema-pedidos-1.0.0.jar                 menú interactivo
 *   java -jar sistema-pedidos-1.0.0.jar --version       muestra la versión
 *   java -jar sistema-pedidos-1.0.0.jar --demo          flujo completo de ejemplo (sin guardar)
 *   java -jar sistema-pedidos-1.0.0.jar --config ruta   usa otro archivo de configuración
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        Path archivoConfig = Path.of("config", "app.properties");
        boolean demo = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--version":
                    System.out.println("Sistema de Pedidos v" + Configuracion.version());
                    return;
                case "--demo":
                    demo = true;
                    break;
                case "--config":
                    if (i + 1 < args.length) {
                        archivoConfig = Path.of(args[++i]);
                    }
                    break;
                default:
                    System.err.println("Opción desconocida: " + args[i]);
                    System.exit(2);
            }
        }

        if (demo) {
            ejecutarDemo();
            return;
        }

        Configuracion config = new Configuracion(archivoConfig);
        if (!"memoria".equalsIgnoreCase(config.modo())) {
            ConexionBD.getInstancia().configurar(config.rutaBaseDatos());
        }
        FabricaRepositorios fabrica = Configuracion.crearFabrica(config.modo());
        new MenuConsola(fabrica, new Scanner(System.in, "UTF-8"), System.out, Configuracion.version()).iniciar();
    }

    /**
     * Recorre el proceso principal de principio a fin en memoria. El pipeline
     * de CI/CD lo usa como prueba de humo de la versión liberada.
     */
    static void ejecutarDemo() {
        System.out.println("=== DEMO Sistema de Pedidos v" + Configuracion.version() + " ===");
        FabricaRepositorios fabrica = Configuracion.crearFabrica("memoria");
        CatalogoServicio catalogo = new CatalogoServicio(fabrica.productos());
        ClienteServicio clientes = new ClienteServicio(fabrica.clientes());
        PedidoServicio pedidos = new PedidoServicio(fabrica, clientes, new CalculadoraTotales());

        System.out.println("Datos de prueba cargados: " + DatosDePrueba.cargar(catalogo, clientes));

        Map<String, Integer> carrito = new LinkedHashMap<>();
        carrito.put("TEN-001", 1);
        carrito.put("PER-002", 1);
        Pedido pedido = pedidos.crearPedido(1, carrito);
        System.out.println("Pedido creado: " + pedido);

        pedidos.cambiarEstado(pedido.getId(), EstadoPedido.PAGADO);
        pedidos.cambiarEstado(pedido.getId(), EstadoPedido.ENVIADO);
        pedidos.cambiarEstado(pedido.getId(), EstadoPedido.ENTREGADO);
        System.out.println("Estado final: " + pedidos.obtener(pedido.getId()).getEstado());

        ReporteVentas r = pedidos.reporteVentas();
        System.out.printf("Reporte: %d pedido(s), total vendido $%,.2f%n", r.pedidosVendidos(), r.totalVendido());
        System.out.println("DEMO OK");
    }
}
