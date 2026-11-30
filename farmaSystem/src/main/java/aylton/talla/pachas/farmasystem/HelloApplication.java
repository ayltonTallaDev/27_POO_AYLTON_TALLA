package aylton.talla.pachas.farmasystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        var loader = new FXMLLoader(
                HelloApplication.class.getResource("view/product-view.fxml")
        );
        stage.setTitle("FarmaSystem | Inventario");
        stage.setScene(new Scene(loader.load(), 760, 430));
        stage.show();
    }
}
