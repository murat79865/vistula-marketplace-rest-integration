package pl.vistula.marketplace.external;

import java.time.Instant;
import java.util.List;
import pl.vistula.marketplace.product.ProductDto;

/**
 * Result of calling the partner API.
 * available=false means the partner API could not be reached; the local part of the application keeps working.
 */
public record ExternalProductsResponse(
        boolean available,
        String source,
        String message,
        Instant fetchedAt,
        List<ProductDto> products) {
}
