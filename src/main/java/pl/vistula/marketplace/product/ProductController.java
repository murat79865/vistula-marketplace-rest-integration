package pl.vistula.marketplace.product;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/** REST API with this application's own products (CRUD). This is the API the partner calls. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ProductDto> findAll(@RequestParam(required = false) String category) {
        List<Product> products = (category == null || category.isBlank())
                ? repository.findAllByOrderByIdAsc()
                : repository.findByCategoryIgnoreCaseOrderByIdAsc(category.trim());
        return products.stream().map(ProductDto::from).toList();
    }

    @GetMapping("/{id}")
    public ProductDto findById(@PathVariable Long id) {
        return ProductDto.from(get(id));
    }

    @PostMapping
    public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductRequest r) {
        Product saved = repository.save(new Product(r.name().trim(), trim(r.description()), r.price(),
                r.currency().toUpperCase(), r.category().trim()));
        return ResponseEntity.created(URI.create("/api/products/" + saved.getId())).body(ProductDto.from(saved));
    }

    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductRequest r) {
        Product product = get(id);
        product.update(r.name().trim(), trim(r.description()), r.price(), r.currency().toUpperCase(), r.category().trim());
        return ProductDto.from(repository.save(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(get(id));
        return ResponseEntity.noContent().build();
    }

    private Product get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Product " + id + " not found"));
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
