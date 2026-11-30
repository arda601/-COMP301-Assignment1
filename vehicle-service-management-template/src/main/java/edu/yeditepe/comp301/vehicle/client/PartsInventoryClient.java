
package edu.yeditepe.comp301.vehicle.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;

@Component
public class PartsInventoryClient {

    private final RestClient client;

    public PartsInventoryClient(
            RestClient.Builder b,
            @Value("${parts.inventory.base-url}") String url) {
        client = b.baseUrl(url).build();
    }

    public PartResponse getPart(Long id) {
        return client.get()
                .uri("/api/parts/{id}", id)
                .retrieve()
                .body(PartResponse.class);
    }

    public AvailabilityResponse checkAvailability(Long id, int quantity) {
        return client.get()
                .uri("/api/parts/{id}/availability?quantity={quantity}",
                        id, quantity)
                .retrieve()
                .body(AvailabilityResponse.class);
    }

    public record PartResponse(
            Long id,
            String partName,
            BigDecimal unitPrice,
            int availableQuantity) {
    }

    public record AvailabilityResponse(
            Long partId,
            int requestedQuantity,
            int availableQuantity,
            boolean available) {
    }
}
