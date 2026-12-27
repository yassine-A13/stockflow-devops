package ma.emsi.stockflow.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import ma.emsi.stockflow.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    @Query("select p from Product p where p.quantity <= p.minimumStock order by p.quantity asc, p.name asc")
    List<Product> findLowStockProducts();

    boolean existsByReferenceIgnoreCase(String reference);

    boolean existsByReferenceIgnoreCaseAndIdNot(String reference, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
