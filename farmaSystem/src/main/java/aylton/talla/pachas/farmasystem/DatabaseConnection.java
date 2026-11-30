package aylton.talla.pachas.farmasystem;
import aylton.talla.pachas.farmasystem.model.ProductDao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                requireEnv("FARMA_DB_URL"),
                requireEnv("FARMA_DB_USER"),
                requireEnv("FARMA_DB_PASSWORD")
        );
    }

    private static String requireEnv(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Falta configurar la variable " + name);
        }
        return value;
    }

    public static void main(String[] args) throws SQLException {
        var products = new ProductDao().findActive();

        System.out.println("Productos activos: " + products.size());

        for (var product : products) {
            System.out.printf("%s | %s | %s | %s | Stock: %d%n",
                    product.code(), product.name(), product.categoryName(),
                    product.presentationName(), product.stock());
        }
    }
}
