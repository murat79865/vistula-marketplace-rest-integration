package pl.vistula.marketplace.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

/**
 * JSON format agreed with the partner application (shared API contract):
 * {"id":1,"name":"...","description":"...","price":19.99,"currency":"PLN","category":"..."}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDto(Long id, String name, String description, BigDecimal price, String currency, String category) {

    public static ProductDto from(Product p) {
        return new ProductDto(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getCurrency(), p.getCategory());
    }
}
