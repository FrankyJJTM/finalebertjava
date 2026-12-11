package franky_torrres.finalp;

import franky_torrres.finalp.controller.MainController;
import franky_torrres.finalp.model.DbConfig;
import franky_torrres.finalp.view.DbLoginDialog;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Optional;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Optional<DbConfig> configOpt = DbLoginDialog.mostrar();
        if (configOpt.isEmpty()) {
            return;
        }

        URL fxmlUrl = App.class.getResource("/franky_torrres/finalp/main-view.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró main-view.fxml en /franky_torrres/finalp/view/main-view.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(loader.load(), 920, 520);

        MainController controller = loader.getController();
        controller.setDbConfig(configOpt.get());

        if (!controller.probarConexion()) {
            return;
        }

        stage.setTitle("Pedidos MySQL (" + configOpt.get().getBaseDatos() + ") - JavaFX");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}