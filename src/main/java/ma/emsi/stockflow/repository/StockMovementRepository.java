package ma.emsi.stockflow.repository;

import java.util.List;
import ma.emsi.stockflow.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findAllByOrderByDateDesc();

    List<StockMovement> findByProductIdOrderByDateDesc(Long productId);
}
