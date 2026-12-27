package ma.emsi.stockflow.dto;

import java.time.Instant;
import ma.emsi.stockflow.entity.MovementType;
import ma.emsi.stockflow.entity.StockMovement;

public record StockMovementResponse(Long id, Long productId, String productName, MovementType type,
                                    int quantity, Instant date, String description) {

    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(movement.getId(), movement.getProduct().getId(),
                movement.getProduct().getName(), movement.getType(), movement.getQuantity(),
                movement.getDate(), movement.getDescription());
    }
}
