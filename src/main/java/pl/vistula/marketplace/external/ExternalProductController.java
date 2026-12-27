package pl.vistula.marketplace.external;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pl.vistula.marketplace.product.ProductDto;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/** Products of the external supplier, retrieved by this backend from the partner's REST API. */
@RestController
@RequestMapping("/api/external-products")
public class ExternalProductController {

    private final PartnerApiClient partner;

    public ExternalProductController(PartnerApiClient partner) {
        this.partner = partner;
    }

    /** Always 200: when the partner is down, "available" is false and the list is empty. */
    @GetMapping
    public ExternalProductsResponse findAll() {
        return partner.fetchAll();
    }

    @GetMapping("/{id}")
    public ProductDto findById(@PathVariable long id) {
        return partner.fetchOne(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "External product " + id + " not found or supplier unavailable"));
    }
}
