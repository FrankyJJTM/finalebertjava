package franky_torrres.finalp.model;

public class Pedido {
    private int id;
    private String cliente;
    private String telefono;
    private String producto;
    private int cantidad;
    private double totalEstimado;
    private String detalles;
    private String estado;

    public Pedido(int id, String cliente, String telefono, String producto,
                  int cantidad, double totalEstimado, String detalles, String estado) {
        this.id = id;
        this.cliente = cliente;
        this.telefono = telefono;
        this.producto = producto;
        this.cantidad = cantidad;
        this.totalEstimado = totalEstimado;
        this.detalles = detalles;
        this.estado = estado;
    }

    public int getId() { return id; }
    public String getCliente() { return cliente; }
    public String getTelefono() { return telefono; }
    public String getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getTotalEstimado() { return totalEstimado; }
    public String getDetalles() { return detalles; }
    public String getEstado() { return estado; }
}