import java.sql.SQLException;
import ua.edu.sabadash.warehouse.ProductRepository;

public class JdbcCheck {
    public static void main(String[] args) throws Exception {
        ProductRepository repo = new ProductRepository(args[0], "sa", "");
        repo.initialize();
        if (args[1].equals("write")) {
            repo.create("PACK-014", "Packing tape", "39.90", "/images/product-1.png");
            System.out.println("CREATE PACK-014: OK");
            require(repo.all().size() == 1 && repo.find("pack-014") != null);
            System.out.println("READ: 1 row; SKU lookup works");
            try {
                repo.create("pack-014", "Duplicate", "10.00", "/images/product-0.png");
                throw new AssertionError("Duplicate accepted");
            } catch (SQLException e) { require("23505".equals(e.getSQLState())); }
            require(repo.update("PACK-014", "Wide packing tape", "49.50"));
            System.out.println("UPDATE PACK-014: 49.50; duplicate rejected (23505)");
        } else {
            ProductRepository.Item item = repo.find("PACK-014");
            require(item != null && "49.50".equals(item.getPrice().toPlainString()));
            System.out.println("REOPEN: PACK-014 persisted with price 49.50");
            require(repo.delete("PACK-014") && repo.find("PACK-014") == null && repo.all().isEmpty());
            System.out.println("DELETE PACK-014: OK; SELECT returned 0 rows");
        }
    }
    private static void require(boolean test) { if (!test) throw new AssertionError("JDBC check failed"); }
}
