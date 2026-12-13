package fr.insa.ecommerce.order;

import java.util.Map;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Appels vers Inventory Service, par son nom Eureka.
 * Le Circuit Breaker protege la creation de commande si le stock
 * ne repond pas : la commande passe alors en attente d'approvisionnement
 * au lieu d'echouer.
 */
@Component
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://inventory-service").build();
    }

    @CircuitBreaker(name = "inventory", fallbackMethod = "checkStockFallback")
    public boolean checkStock(Long productId, int quantity) {
        Map<?, ?> response = restClient.get()
                .uri("/inventory/items/{id}/check?quantity={qty}", productId, quantity)
                .retrieve()
                .body(Map.class);
        return response != null && Boolean.TRUE.equals(response.get("sufficient"));
    }

    /** Secours : stock considere comme non verifiable, donc insuffisant. */
    public boolean checkStockFallback(Long productId, int quantity, Throwable cause) {
        return false;
    }

    public void decrementStock(Long productId, int quantity) {
        restClient.put()
                .uri("/inventory/items/{id}/decrement?quantity={qty}", productId, quantity)
                .retrieve()
                .toBodilessEntity();
    }

    public void createPendingOrder(Long orderId, Long productId, int quantity) {
        restClient.post()
                .uri("/inventory/pending")
                .body(Map.of("orderId", orderId, "productId", productId, "quantity", quantity))
                .retrieve()
                .toBodilessEntity();
    }
}
