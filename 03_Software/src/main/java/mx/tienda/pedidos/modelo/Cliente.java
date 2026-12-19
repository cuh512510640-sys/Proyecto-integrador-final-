package mx.tienda.pedidos.modelo;

/** Cliente que realiza pedidos. */
public class Cliente {

    private int id;
    private final String nombre;
    private final String telefono;
    private final String correo;

    public Cliente(String nombre, String telefono, String correo) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }

    @Override
    public String toString() {
        return String.format("#%d %-25s tel: %s  %s", id, nombre, telefono, correo == null ? "" : correo);
    }
}
