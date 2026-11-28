package ua.edu.sabadash.warehouse;

import java.sql.SQLException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class WarehouseApplication {
    public static void main(String[] args) { SpringApplication.run(WarehouseApplication.class, args); }

    @Bean
    ProductRepository productRepository(@Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username}") String user,
            @Value("${spring.datasource.password}") String password) throws SQLException {
        ProductRepository repo = new ProductRepository(url, user, password);
        repo.initialize();
        return repo;
    }
}
