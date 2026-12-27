package pl.vistula.marketplace.external;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.vistula.marketplace.product.ProductDto;

/**
 * Calls the partner application's REST API from the backend (never its database).
 * Uses a connect and request timeout, and falls back gracefully when the partner is unavailable.
 */
@Service
public class PartnerApiClient {

    private static final Logger log = LoggerFactory.getLogger(PartnerApiClient.class);

    private final String apiUrl;
    private final Duration timeout;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public PartnerApiClient(@Value("${app.partner.api-url:}") String apiUrl,
                            @Value("${app.partner.timeout-ms:5000}") long timeoutMs,
                            ObjectMapper objectMapper) {
        this.apiUrl = normalize(apiUrl);
        this.timeout = Duration.ofMillis(timeoutMs);
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public boolean isConfigured() {
        return !apiUrl.isEmpty();
    }

    public String getApiUrl() {
        return apiUrl;
    }

    /** GET {partner}/api/products */
    public ExternalProductsResponse fetchAll() {
        if (!isConfigured()) {
            return unavailable("Partner API URL is not configured (set PARTNER_API_URL).");
        }
        try {
            HttpResponse<String> response = send(apiUrl);
            if (response.statusCode() != 200) {
                return unavailable("Partner API responded with HTTP " + response.statusCode() + ".");
            }
            List<ProductDto> products = parseList(objectMapper.readTree(response.body()));
            return new ExternalProductsResponse(true, apiUrl, "OK", Instant.now(), products);
        } catch (Exception e) {
            log.warn("Partner API unavailable: {}", e.toString());
            return unavailable("External supplier is temporarily unavailable. Please try again later.");
        }
    }

    /** GET {partner}/api/products/{id} - empty when not found or unavailable. */
    public Optional<ProductDto> fetchOne(long id) {
        if (!isConfigured()) {
            return Optional.empty();
        }
        try {
            HttpResponse<String> response = send(apiUrl + "/" + id);
            if (response.statusCode() != 200) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.treeToValue(objectMapper.readTree(response.body()), ProductDto.class));
        } catch (Exception e) {
            log.warn("Partner API unavailable: {}", e.toString());
            return Optional.empty();
        }
    }

    private HttpResponse<String> send(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(timeout)
                .header("Accept", "application/json")
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /** Accepts a plain JSON array, or an object wrapping the array in "products", "content" or "data". */
    private List<ProductDto> parseList(JsonNode root) throws Exception {
        JsonNode array = root;
        if (root != null && root.isObject()) {
            for (String field : List.of("products", "content", "data", "items")) {
                if (root.has(field) && root.get(field).isArray()) {
                    array = root.get(field);
                    break;
                }
            }
        }
        if (array == null || !array.isArray()) {
            throw new IllegalStateException("Unexpected JSON format from partner API");
        }
        List<ProductDto> products = new ArrayList<>();
        for (JsonNode node : array) {
            products.add(objectMapper.treeToValue(node, ProductDto.class));
        }
        return products;
    }

    private ExternalProductsResponse unavailable(String message) {
        return new ExternalProductsResponse(false, apiUrl, message, Instant.now(), List.of());
    }

    /** "https://x.onrender.com" or "https://x.onrender.com/" become "https://x.onrender.com/api/products". */
    private static String normalize(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        String u = url.trim();
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        if (!u.endsWith("/api/products")) {
            u = u + "/api/products";
        }
        return u;
    }
}
