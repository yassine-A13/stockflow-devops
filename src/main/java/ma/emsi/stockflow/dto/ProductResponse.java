package ma.emsi.stockflow.dto;

import java.math.BigDecimal;
import java.time.Instant;
import ma.emsi.stockflow.entity.Product;

public record ProductResponse(Long id, String name, String description, String reference,
                              BigDecimal purchasePrice, BigDecimal sellingPrice, int quantity,
                              int minimumStock, Instant createdAt, Instant updatedAt) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getReference(), product.getPurchasePrice(), product.getSellingPrice(),
                product.getQuantity(), product.getMinimumStock(), product.getCreatedAt(), product.getUpdatedAt());
    }
}
