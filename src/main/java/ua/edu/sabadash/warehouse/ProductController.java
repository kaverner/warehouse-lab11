package ua.edu.sabadash.warehouse;

import java.sql.SQLException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository repo;
    public ProductController(ProductRepository repo) { this.repo = repo; }

    @GetMapping
    public List<ProductRepository.Item> all() throws SQLException { return repo.all(); }

    @GetMapping("/{sku}")
    public ProductRepository.Item one(@PathVariable String sku) throws SQLException {
        ProductRepository.Item item = repo.find(sku);
        if (item == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return item;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductRepository.Item create(@RequestBody Input input) throws SQLException {
        try { return repo.create(input.sku, input.name, input.price, "/images/product-0.png"); }
        catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate SKU");
            throw e;
        }
    }

    @PutMapping("/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable String sku, @RequestBody Input input) throws SQLException {
        if (!repo.update(sku, input.name, input.price)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String sku) throws SQLException {
        if (!repo.delete(sku)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public void invalidInput() { }

    public static final class Input { public String sku, name, price; }
}
