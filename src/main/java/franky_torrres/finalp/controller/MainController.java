package franky_torrres.finalp.controller;

import franky_torrres.finalp.model.DbConfig;
import franky_torrres.finalp.model.Pedido;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.sql.*;
import java.util.List;
import java.util.Locale;

public class MainController {

    private record ProductoCatalogo(String nombre, double precio) {}

    private static final List<ProductoCatalogo> CATALOGO = List.of(
            new ProductoCatalogo("Mesa de Comedor Roble", 1450.0),
            new ProductoCatalogo("Escritorio Industrial Cedro", 820.0),
            new ProductoCatalogo("Rack TV Flotante Minimalista", 650.0),
            new ProductoCatalogo("Silla Nórdica Artesanal", 290.0),
            new ProductoCatalogo("Estantería Librero Modular", 980.0),
            new ProductoCatalogo("Mueble Personalizado a Medida", 500.0)
    );

    private DbConfig config;
    private final ObservableList<Pedido> pedidosData = FXCollections.observableArrayList();

    @FXML private TextField txtCliente, txtTelefono, txtCantidad, txtTotal, txtDetalles;
    @FXML private ComboBox<ProductoCatalogo> cmbProducto;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TableView<Pedido> tabla;
    @FXML private TableColumn<Pedido, Integer> colId, colCant;
    @FXML private TableColumn<Pedido, String> colCliente, colTel, colProd, colEstado, colDet;
    @FXML private TableColumn<Pedido, Double> colTotal;

    public void setDbConfig(DbConfig config) {
        this.config = config;
        cargarPedidos();
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colProd.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colCant.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalEstimado"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colDet.setCellValueFactory(new PropertyValueFactory<>("detalles"));

        tabla.setItems(pedidosData);

        cmbProducto.setItems(FXCollections.observableArrayList(CATALOGO));
        cmbProducto.setConverter(new StringConverter<>() {
            @Override
            public String toString(ProductoCatalogo p) {
                return p == null ? "" : p.nombre() + " (S/ " + String.format(Locale.US, "%.0f", p.precio()) + ")";
            }

            @Override
            public ProductoCatalogo fromString(String s) {
                return null;
            }
        });
        cmbProducto.getSelectionModel().selectFirst();
        cmbProducto.valueProperty().addListener((obs, oldVal, newVal) -> calcularTotalAutomatico());
        txtCantidad.textProperty().addListener((obs, oldVal, newVal) -> {
            String limpio = newVal == null ? "" : newVal.trim();
            if (!limpio.isEmpty()) {
                calcularTotalAutomatico();
            }
        });
        calcularTotalAutomatico();

        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Completado"));
        cmbEstado.setValue("Pendiente");
    }

    private void calcularTotalAutomatico() {
        ProductoCatalogo prod = cmbProducto.getValue();
        if (prod == null) return;
        int cant = 1;
        try {
            cant = Math.max(1, Integer.parseInt(txtCantidad.getText().trim()));
        } catch (NumberFormatException ignored) {
            cant = 1;
        }
        double total = prod.precio() * cant;
        txtTotal.setText(String.format(Locale.US, "%.2f", total));
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUsuario(),
                config.getContraseña()
        );
    }

    public boolean probarConexion() {
        try (Connection conn = conectar()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            alerta("No se pudo conectar a MySQL:\n" + e.getMessage());
            return false;
        }
    }

    @FXML
    private void cargarPedidos() {
        if (config == null) return;
        pedidosData.clear();
        String sql = "SELECT id, cliente, telefono, producto, cantidad, total_estimado, detalles, estado FROM pedidos ORDER BY fecha DESC";
        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                pedidosData.add(new Pedido(
                        rs.getInt("id"),
                        rs.getString("cliente"),
                        rs.getString("telefono"),
                        rs.getString("producto"),
                        rs.getInt("cantidad"),
                        rs.getDouble("total_estimado"),
                        rs.getString("detalles"),
                        rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            alerta("Error al leer de MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void guardarPedido() {
        String cliente = txtCliente.getText().trim();
        String telefono = txtTelefono.getText().trim();
        ProductoCatalogo prod = cmbProducto.getValue();
        if (cliente.isEmpty() || telefono.isEmpty() || prod == null) {
            alerta("Completa cliente, teléfono y selecciona un producto.");
            return;
        }

        int cantidad = Math.max(1, Integer.parseInt(txtCantidad.getText().trim().isEmpty() ? "1" : txtCantidad.getText().trim()));
        double total = Double.parseDouble(txtTotal.getText().trim().isEmpty() ? "0" : txtTotal.getText().trim());
        String detalles = txtDetalles.getText().trim().isEmpty() ? "Sin detalles" : txtDetalles.getText().trim();

        String sql = "INSERT INTO pedidos (cliente, telefono, producto, cantidad, total_estimado, detalles) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente);
            ps.setString(2, telefono);
            ps.setString(3, prod.nombre());
            ps.setInt(4, cantidad);
            ps.setDouble(5, total);
            ps.setString(6, detalles);
            ps.executeUpdate();

            txtCliente.clear();
            txtTelefono.clear();
            txtDetalles.clear();
            txtCantidad.setText("1");
            cmbProducto.getSelectionModel().selectFirst();
            calcularTotalAutomatico();
            cargarPedidos();
        } catch (Exception e) {
            alerta("Error al guardar en MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarEstadoSeleccionado() {
        Pedido sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta("Selecciona un pedido de la tabla."); return; }

        String sql = "UPDATE pedidos SET estado = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cmbEstado.getValue());
            ps.setInt(2, sel.getId());
            ps.executeUpdate();
            cargarPedidos();
        } catch (SQLException e) {
            alerta("Error al actualizar estado: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarSeleccionado() {
        Pedido sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta("Selecciona un pedido de la tabla."); return; }

        String sql = "DELETE FROM pedidos WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sel.getId());
            ps.executeUpdate();
            cargarPedidos();
        } catch (SQLException e) {
            alerta("Error al eliminar pedido: " + e.getMessage());
        }
    }

    private void alerta(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}