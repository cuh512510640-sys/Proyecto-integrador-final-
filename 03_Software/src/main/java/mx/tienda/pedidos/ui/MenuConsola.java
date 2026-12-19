package mx.tienda.pedidos.ui;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

import mx.tienda.pedidos.excepciones.TiendaException;
import mx.tienda.pedidos.excepciones.ValidacionException;
import mx.tienda.pedidos.fabrica.DatosProducto;
import mx.tienda.pedidos.modelo.Categoria;
import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.LineaPedido;
import mx.tienda.pedidos.modelo.Pedido;
import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.servicio.CalculadoraTotales;
import mx.tienda.pedidos.servicio.CatalogoServicio;
import mx.tienda.pedidos.servicio.ClienteServicio;
import mx.tienda.pedidos.servicio.DatosDePrueba;
import mx.tienda.pedidos.servicio.PedidoServicio;
import mx.tienda.pedidos.servicio.ReporteVentas;

/**
 * Interfaz de consola. Solo lee datos, llama a los servicios y muestra
 * resultados; no contiene reglas de negocio. Cualquier error previsible se
 * muestra como mensaje y el menú continúa (RNF-03).
 */
public class MenuConsola {

    private final CatalogoServicio catalogo;
    private final ClienteServicio clientes;
    private final PedidoServicio pedidos;
    private final Scanner entrada;
    private final PrintStream salida;
    private final String version;

    public MenuConsola(FabricaRepositorios fabrica, Scanner entrada, PrintStream salida, String version) {
        this.catalogo = new CatalogoServicio(fabrica.productos());
        this.clientes = new ClienteServicio(fabrica.clientes());
        this.pedidos = new PedidoServicio(fabrica, this.clientes, new CalculadoraTotales());
        this.entrada = entrada;
        this.salida = salida;
        this.version = version;
    }

    public void iniciar() {
        salida.println("==============================================");
        salida.println("  Sistema de Pedidos - Tienda de Tenis y Perfumes");
        salida.println("  Versión " + version);
        salida.println("==============================================");
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            salida.print("Opción: ");
            if (!entrada.hasNextLine()) {
                break; // fin de la entrada
            }
            String opcion = entrada.nextLine();
            try {
                continuar = ejecutar(opcion.trim());
            } catch (TiendaException e) {
                salida.println("  [!] " + e.getMessage());
            } catch (NumberFormatException e) {
                salida.println("  [!] Escribe un número válido");
            }
        }
        salida.println("Hasta luego.");
    }

    private void mostrarMenu() {
        salida.println();
        salida.println("--- CATÁLOGO ---------------  --- PEDIDOS -----------------");
        salida.println(" 1. Ver catálogo                 8. Crear pedido");
        salida.println(" 2. Buscar producto              9. Ver pedidos");
        salida.println(" 3. Registrar producto          10. Ver detalle de un pedido");
        salida.println(" 4. Actualizar stock            11. Cambiar estado de pedido");
        salida.println(" 5. Crear variante de producto  12. Reporte de ventas");
        salida.println("--- CLIENTES ---------------  --- OTROS -------------------");
        salida.println(" 6. Registrar cliente           13. Cargar datos de prueba");
        salida.println(" 7. Ver clientes                 0. Salir");
    }

    private boolean ejecutar(String opcion) {
        switch (opcion) {
            case "1": imprimirProductos(catalogo.listar()); break;
            case "2": imprimirProductos(catalogo.buscar(leer("Texto a buscar (nombre, marca o SKU)"))); break;
            case "3": registrarProducto(); break;
            case "4": actualizarStock(); break;
            case "5": crearVariante(); break;
            case "6": registrarCliente(); break;
            case "7": clientes.listar().forEach(c -> salida.println("  " + c)); break;
            case "8": crearPedido(); break;
            case "9": verPedidos(); break;
            case "10": verDetalle(pedidos.obtener(leerEntero("Número de pedido"))); break;
            case "11": cambiarEstado(); break;
            case "12": reporte(); break;
            case "13":
                salida.println("  Registros agregados: " + DatosDePrueba.cargar(catalogo, clientes));
                break;
            case "0": return false;
            default: salida.println("  [!] Opción no válida");
        }
        return true;
    }

    private void registrarProducto() {
        String tipo = leer("Tipo (T = tenis, P = perfume)").trim().toUpperCase(Locale.ROOT);
        String sku = leer("SKU (ej. TEN-010)");
        String nombre = leer("Nombre");
        String marca = leer("Marca");
        BigDecimal precio = leerDecimal("Precio sin IVA");
        int stock = leerEntero("Stock inicial");
        Producto p;
        if (tipo.equals("T")) {
            double talla = Double.parseDouble(leer("Talla (22 a 31, ej. 26.5)"));
            String color = leer("Color");
            p = catalogo.registrar(Categoria.TENIS, DatosProducto.tenis(sku, nombre, marca, precio, stock, talla, color));
        } else if (tipo.equals("P")) {
            int ml = leerEntero("Mililitros");
            String conc = leer("Concentración (EDT, EDP, PARFUM, COLONIA)");
            p = catalogo.registrar(Categoria.PERFUME, DatosProducto.perfume(sku, nombre, marca, precio, stock, ml, conc));
        } else {
            throw new ValidacionException("Tipo inválido: escribe T o P");
        }
        salida.println("  Producto registrado: " + p);
    }

    private void actualizarStock() {
        Producto p = catalogo.actualizarStock(leer("SKU"), leerEntero("Nuevo stock"));
        salida.println("  Stock actualizado: " + p);
    }

    private void crearVariante() {
        String original = leer("SKU del producto original");
        String nuevo = leer("SKU de la variante");
        double valor = Double.parseDouble(leer("Nueva talla (tenis) o mililitros (perfume)"));
        salida.println("  Variante creada (stock 0): " + catalogo.crearVariante(original, nuevo, valor));
    }

    private void registrarCliente() {
        String nombre = leer("Nombre completo");
        String tel = leer("Teléfono (10 dígitos)");
        String correo = leer("Correo (opcional, Enter para omitir)");
        salida.println("  Cliente registrado: " + clientes.registrar(nombre, tel, correo));
    }

    private void crearPedido() {
        int clienteId = leerEntero("Número de cliente");
        Map<String, Integer> carrito = new LinkedHashMap<>();
        salida.println("  Agrega productos. Deja el SKU vacío para terminar.");
        while (true) {
            String sku = leer("  SKU");
            if (sku.isBlank()) {
                break;
            }
            carrito.merge(sku.trim().toUpperCase(Locale.ROOT), leerEntero("  Cantidad"), Integer::sum);
        }
        Pedido p = pedidos.crearPedido(clienteId, carrito);
        salida.println("  Pedido creado.");
        verDetalle(p);
    }

    private void verPedidos() {
        String filtro = leer("Estado (Enter = todos; REGISTRADO, PAGADO, ENVIADO, ENTREGADO, CANCELADO)");
        List<Pedido> lista = filtro.isBlank()
                ? pedidos.listar()
                : pedidos.listarPorEstado(leerEstado(filtro));
        if (lista.isEmpty()) {
            salida.println("  No hay pedidos.");
        }
        lista.forEach(p -> salida.println("  " + p));
    }

    private void cambiarEstado() {
        int id = leerEntero("Número de pedido");
        Pedido actual = pedidos.obtener(id);
        salida.println("  Estado actual: " + actual.getEstado()
                + "  Permitidos: " + actual.getEstado().siguientesPermitidos());
        Pedido p = pedidos.cambiarEstado(id, leerEstado(leer("Nuevo estado")));
        salida.println("  Pedido #" + p.getId() + " ahora está " + p.getEstado());
    }

    private void reporte() {
        ReporteVentas r = pedidos.reporteVentas();
        salida.printf("  Pedidos vendidos: %d%n  Total vendido: $%,.2f%n", r.pedidosVendidos(), r.totalVendido());
        salida.println("  Piezas vendidas por producto:");
        r.piezasPorSku().forEach((sku, n) -> salida.println("    " + sku + ": " + n));
    }

    private void verDetalle(Pedido p) {
        salida.println("  " + p);
        for (LineaPedido l : p.getLineas()) {
            salida.printf("    %-8s %-28s x%-3d $%,10.2f%n", l.getSku(), l.getNombreProducto(), l.getCantidad(), l.subtotal());
        }
        salida.printf("    Subtotal  $%,10.2f%n    Descuento $%,10.2f%n    IVA 16%%   $%,10.2f%n    TOTAL     $%,10.2f%n",
                p.getSubtotal(), p.getDescuento(), p.getIva(), p.getTotal());
    }

    private void imprimirProductos(List<Producto> lista) {
        if (lista.isEmpty()) {
            salida.println("  No hay productos.");
        }
        lista.forEach(p -> salida.println("  " + p));
    }

    private EstadoPedido leerEstado(String texto) {
        try {
            return EstadoPedido.valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidacionException("Estado inválido: " + texto);
        }
    }

    private String leer(String etiqueta) {
        salida.print(etiqueta + ": ");
        return entrada.hasNextLine() ? entrada.nextLine() : "";
    }

    private int leerEntero(String etiqueta) {
        return Integer.parseInt(leer(etiqueta).trim());
    }

    private BigDecimal leerDecimal(String etiqueta) {
        return new BigDecimal(leer(etiqueta).trim());
    }
}
