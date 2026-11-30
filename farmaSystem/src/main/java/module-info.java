module aylton.talla.pachas.farmasystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens aylton.talla.pachas.farmasystem to javafx.fxml;
    opens aylton.talla.pachas.farmasystem.controller to javafx.fxml;
    exports aylton.talla.pachas.farmasystem;
}