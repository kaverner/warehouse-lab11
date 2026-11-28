package ua.edu.sabadash.warehouse;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductRepository {
    private final String url, user, password;

    public ProductRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void initialize() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS product (sku VARCHAR(30) PRIMARY KEY, "
                    + "name VARCHAR(80) NOT NULL, price DECIMAL(8,2) NOT NULL CHECK (price > 0), "
                    + "image VARCHAR(80) NOT NULL)");
        }
    }

    public List<Item> all() throws SQLException {
        List<Item> items = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement(
                "SELECT sku, name, price, image FROM product ORDER BY sku"); ResultSet rows = s.executeQuery()) {
            while (rows.next()) items.add(read(rows));
        }
        return items;
    }

    public Item find(String sku) throws SQLException {
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement(
                "SELECT sku, name, price, image FROM product WHERE sku = ?")) {
            s.setString(1, normalize(sku));
            try (ResultSet rows = s.executeQuery()) { return rows.next() ? read(rows) : null; }
        }
    }

    public Item create(String sku, String name, String price, String image) throws SQLException {
        Item item = item(sku, name, price, image);
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement(
                "INSERT INTO product (sku, name, price, image) VALUES (?, ?, ?, ?)")) {
            s.setString(1, item.sku); s.setString(2, item.name); s.setBigDecimal(3, item.price); s.setString(4, item.image);
            s.executeUpdate();
        }
        return item;
    }

    public boolean update(String sku, String name, String price) throws SQLException {
        Item item = item(sku, name, price, null);
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement(
                "UPDATE product SET name = ?, price = ? WHERE sku = ?")) {
            s.setString(1, item.name); s.setBigDecimal(2, item.price); s.setString(3, item.sku);
            return s.executeUpdate() == 1;
        }
    }

    public boolean delete(String sku) throws SQLException {
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement("DELETE FROM product WHERE sku = ?")) {
            s.setString(1, normalize(sku));
            return s.executeUpdate() == 1;
        }
    }

    private static String normalize(String sku) {
        if (sku == null || !sku.matches("[A-Za-z0-9_-]{1,30}")) throw new IllegalArgumentException("Invalid SKU");
        return sku.toUpperCase(Locale.ROOT);
    }

    private static Item item(String sku, String name, String price, String image) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 80 || price == null ||
                !price.matches("[0-9]{1,6}(\\.[0-9]{1,2})?")) throw new IllegalArgumentException("Invalid product");
        BigDecimal amount = new BigDecimal(price).setScale(2);
        if (amount.signum() <= 0) throw new IllegalArgumentException("Price must be positive");
        return new Item(normalize(sku), name.trim(), amount, image);
    }

    private static Item read(ResultSet row) throws SQLException {
        return new Item(row.getString("sku"), row.getString("name"), row.getBigDecimal("price"), row.getString("image"));
    }

    public static final class Item {
        private final String sku, name, image;
        private final BigDecimal price;
        Item(String sku, String name, BigDecimal price, String image) {
            this.sku = sku; this.name = name; this.price = price; this.image = image;
        }
        public String getSku() { return sku; }
        public String getName() { return name; }
        public BigDecimal getPrice() { return price; }
        public String getImage() { return image; }
    }
}
