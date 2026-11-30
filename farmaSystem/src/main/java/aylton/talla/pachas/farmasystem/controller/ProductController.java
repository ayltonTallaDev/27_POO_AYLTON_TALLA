package aylton.talla.pachas.farmasystem.controller;

import aylton.talla.pachas.farmasystem.model.CatalogOption;
import aylton.talla.pachas.farmasystem.model.Product;
import aylton.talla.pachas.farmasystem.model.ProductDao;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;

public final class ProductController {

    private final ProductDao dao = new ProductDao();

    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, String> codeColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, String> presentationColumn;
    @FXML private TableColumn<Product, BigDecimal> priceColumn;
    @FXML private TableColumn<Product, Integer> stockColumn;

    @FXML private TextField codeField;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private ComboBox<CatalogOption> categoryBox;
    @FXML private ComboBox<CatalogOption> presentationBox;
    @FXML private ComboBox<String> originBox;
    @FXML private CheckBox availableBox;

    @FXML
    private void initialize() {
        codeColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().code()));
        nameColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().name()));
        categoryColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().categoryName()));
        presentationColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().presentationName()));
        priceColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().price()));
        stockColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().stock()));

        originBox.getItems().setAll("Nacional", "Importado");
        originBox.setValue("Nacional");

        refreshProducts();

        try {
            categoryBox.getItems().setAll(dao.findActiveCategories());
            presentationBox.getItems().setAll(dao.findActivePresentations());
        } catch (SQLException exception) {
            showError("No se pudieron cargar los catálogos", exception.getMessage());
        }
    }

    @FXML
    private void registerProduct() {
        String code = codeField.getText().strip();
        String name = nameField.getText().strip();
        CatalogOption category = categoryBox.getValue();
        CatalogOption presentation = presentationBox.getValue();
        String origin = originBox.getValue();

        if (code.isEmpty() || code.length() > 20
                || name.isEmpty() || name.length() > 150
                || category == null || presentation == null || origin == null) {
            showError("Revisa el formulario",
                    "Ingresa un código de hasta 20 caracteres y un nombre de hasta 150. "
                            + "Selecciona una categoría, una presentación y un origen.");
            return;
        }

        try {
            BigDecimal price = new BigDecimal(priceField.getText().strip().replace(',', '.'));
            int stock = Integer.parseInt(stockField.getText().strip());

            if (price.signum() <= 0 || price.scale() > 2
                    || price.compareTo(new BigDecimal("99999999.99")) > 0 || stock < 0) {
                showError("Revisa el precio y el stock",
                        "Ingresa un precio entre 0.01 y 99999999.99 con hasta dos decimales "
                                + "y un stock entero mayor o igual a cero.");
                return;
            }

            dao.insert(code, name, category.id(), presentation.id(),
                    price, stock, origin, availableBox.isSelected());
        } catch (NumberFormatException exception) {
            showError("Datos inválidos", "Ingresa un precio decimal y un stock entero.");
            return;
        } catch (SQLException exception) {
            String message = exception.getErrorCode() == 1062
                    ? "Ya existe un producto con ese código."
                    : exception.getMessage();
            showError("No se pudo registrar el producto", message);
            return;
        }

        codeField.clear();
        nameField.clear();
        priceField.clear();
        stockField.setText("0");
        refreshProducts();
    }

    private void refreshProducts() {
        try {
            productTable.getItems().setAll(dao.findActive());
        } catch (SQLException exception) {
            showError("No se pudo actualizar el listado", exception.getMessage());
        }
    }

    private void showError(String title, String message) {
        var alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(title);
        alert.show();
    }
}