package franky_torrres.finalp.view;

import franky_torrres.finalp.model.DbConfig;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

public class DbLoginDialog {

    public static Optional<DbConfig> mostrar() {
        Dialog<DbConfig> dialog = new Dialog<>();
        dialog.setTitle("Conexión a Base de Datos MySQL");
        dialog.setHeaderText("Ingresa los datos de conexión a MySQL");

        ButtonType btnConectar = new ButtonType("Conectar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConectar, ButtonType.CANCEL);

        TextField txtEndpoint = new TextField("database-1.c7owtlv0v37t.us-east-1.rds.amazonaws.com");
        TextField txtPuerto = new TextField("3306");
        TextField txtUsuario = new TextField("franky");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setText("987654321");
        TextField txtBaseDatos = new TextField("final");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        grid.add(new Label("Endpoint / Host:"), 0, 0);
        grid.add(txtEndpoint, 1, 0);

        grid.add(new Label("Puerto:"), 0, 1);
        grid.add(txtPuerto, 1, 1);

        grid.add(new Label("Usuario:"), 0, 2);
        grid.add(txtUsuario, 1, 2);

        grid.add(new Label("Contraseña:"), 0, 3);
        grid.add(txtPassword, 1, 3);

        grid.add(new Label("Base de datos:"), 0, 4);
        grid.add(txtBaseDatos, 1, 4);

        txtEndpoint.setPrefWidth(340);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(boton -> {
            if (boton == btnConectar) {
                return new DbConfig(
                        txtEndpoint.getText(),
                        txtPuerto.getText(),
                        txtUsuario.getText(),
                        txtPassword.getText(),
                        txtBaseDatos.getText()
                );
            }
            return null;
        });

        return dialog.showAndWait();
    }
}