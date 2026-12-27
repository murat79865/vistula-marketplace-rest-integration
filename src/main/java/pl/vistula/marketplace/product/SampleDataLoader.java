package pl.vistula.marketplace.product;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Inserts a few example products when the database is empty. */
@Component
@Profile("!test")
public class SampleDataLoader implements CommandLineRunner {

    private final ProductRepository repository;

    public SampleDataLoader(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(new Product("Laptop Pro 15", "15-inch laptop, 16 GB RAM, 512 GB SSD", new BigDecimal("4299.00"), "PLN", "Electronics"));
        repository.save(new Product("Wireless Mouse", "Ergonomic Bluetooth mouse", new BigDecimal("89.99"), "PLN", "Electronics"));
        repository.save(new Product("Office Chair", "Adjustable chair with lumbar support", new BigDecimal("649.00"), "PLN", "Furniture"));
        repository.save(new Product("Java Programming Book", "Modern Java from basics to Spring Boot", new BigDecimal("119.50"), "PLN", "Books"));
        repository.save(new Product("Coffee Mug", "Vistula University ceramic mug, 350 ml", new BigDecimal("29.00"), "PLN", "Home"));
    }
}
