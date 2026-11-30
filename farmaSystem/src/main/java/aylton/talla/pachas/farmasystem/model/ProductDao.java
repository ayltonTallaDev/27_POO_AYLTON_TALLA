package aylton.talla.pachas.farmasystem.model;

import aylton.talla.pachas.farmasystem.DatabaseConnection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public final class ProductDao {

    public List<Product> findActive() throws SQLException {
        String sql = """
                SELECT p.product_id, p.product_code, p.name,
                       p.category_id, c.name AS category_name,
                       p.presentation_id, pr.name AS presentation_name,
                       p.price, p.stock, p.origin, p.available, p.status
                FROM product p
                JOIN category c ON c.category_id = p.category_id
                JOIN presentation pr ON pr.presentation_id = p.presentation_id
                WHERE p.status = 'A'
                ORDER BY p.product_id
                """;

        List<Product> products = new ArrayList<>();

        try (var connection = DatabaseConnection.getConnection();
             var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {

            while (rows.next()) {
                products.add(new Product(
                        rows.getInt("product_id"),
                        rows.getString("product_code"),
                        rows.getString("name"),
                        rows.getInt("category_id"),
                        rows.getString("category_name"),
                        rows.getInt("presentation_id"),
                        rows.getString("presentation_name"),
                        rows.getBigDecimal("price"),
                        rows.getInt("stock"),
                        rows.getString("origin"),
                        rows.getBoolean("available"),
                        rows.getString("status")
                ));
            }
        }

        return products;
    }

    public void insert(String code, String name, int categoryId, int presentationId,
                       BigDecimal price, int stock, String origin, boolean available)
            throws SQLException {
        String sql = """
            INSERT INTO product (
                product_code, name, category_id, presentation_id,
                price, stock, origin, available
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (var connection = DatabaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setString(2, name);
            statement.setInt(3, categoryId);
            statement.setInt(4, presentationId);
            statement.setBigDecimal(5, price);
            statement.setInt(6, stock);
            statement.setString(7, origin);
            statement.setBoolean(8, available);
            statement.executeUpdate();
        }
    }

    public List<CatalogOption> findActiveCategories() throws SQLException {
        return findCatalogOptions("""
            SELECT category_id AS id, name
            FROM category
            WHERE status = 'A'
            ORDER BY name
            """);
    }

    public List<CatalogOption> findActivePresentations() throws SQLException {
        return findCatalogOptions("""
            SELECT presentation_id AS id, name
            FROM presentation
            WHERE status = 'A'
            ORDER BY name
            """);
    }

    private List<CatalogOption> findCatalogOptions(String sql) throws SQLException {
        List<CatalogOption> options = new ArrayList<>();

        try (var connection = DatabaseConnection.getConnection();
             var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {

            while (rows.next()) {
                options.add(new CatalogOption(
                        rows.getInt("id"),
                        rows.getString("name")
                ));
            }
        }

        return options;
    }

    public boolean update(int productId, String code, String name,
                          int categoryId, int presentationId, BigDecimal price,
                          int stock, String origin, boolean available)
            throws SQLException {
        String sql = """
            UPDATE product
            SET product_code = ?, name = ?, category_id = ?,
                presentation_id = ?, price = ?, stock = ?,
                origin = ?, available = ?
            WHERE product_id = ? AND status = 'A'
            """;

        try (var connection = DatabaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setString(2, name);
            statement.setInt(3, categoryId);
            statement.setInt(4, presentationId);
            statement.setBigDecimal(5, price);
            statement.setInt(6, stock);
            statement.setString(7, origin);
            statement.setBoolean(8, available);
            statement.setInt(9, productId);

            return statement.executeUpdate() > 0;
        }
    }
}

