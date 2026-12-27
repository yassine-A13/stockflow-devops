package ma.emsi.stockflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, unique = true, length = 80)
    private String reference;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int minimumStock;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected Product() {
    }

    public Product(String name, String description, String reference, BigDecimal purchasePrice,
                   BigDecimal sellingPrice, int quantity, int minimumStock) {
        this.name = name;
        this.description = description;
        this.reference = reference;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
    }

    public void update(String name, String description, String reference, BigDecimal purchasePrice,
                       BigDecimal sellingPrice, int minimumStock) {
        this.name = name;
        this.description = description;
        this.reference = reference;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.minimumStock = minimumStock;
    }

    public void increaseStock(int amount) {
        quantity += amount;
    }

    public void decreaseStock(int amount) {
        if (amount > quantity) {
            throw new IllegalArgumentException("Stock insuffisant");
        }
        quantity -= amount;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getReference() { return reference; }
    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public BigDecimal getSellingPrice() { return sellingPrice; }
    public int getQuantity() { return quantity; }
    public int getMinimumStock() { return minimumStock; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
