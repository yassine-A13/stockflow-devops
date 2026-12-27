package ma.emsi.stockflow.service;

import java.util.List;
import ma.emsi.stockflow.dto.StockMovementRequest;
import ma.emsi.stockflow.dto.StockMovementResponse;
import ma.emsi.stockflow.entity.MovementType;
import ma.emsi.stockflow.entity.Product;
import ma.emsi.stockflow.entity.StockMovement;
import ma.emsi.stockflow.exception.BusinessException;
import ma.emsi.stockflow.exception.ResourceNotFoundException;
import ma.emsi.stockflow.repository.ProductRepository;
import ma.emsi.stockflow.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StockMovementService {

    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    public StockMovementService(ProductRepository productRepository, StockMovementRepository movementRepository) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional
    public StockMovementResponse entry(StockMovementRequest request) {
        return move(request, MovementType.ENTRY);
    }

    @Transactional
    public StockMovementResponse exit(StockMovementRequest request) {
        return move(request, MovementType.EXIT);
    }

    public List<StockMovementResponse> findAll() {
        return movementRepository.findAllByOrderByDateDesc().stream().map(StockMovementResponse::from).toList();
    }

    public List<StockMovementResponse> findByProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Produit introuvable : " + productId);
        }
        return movementRepository.findByProductIdOrderByDateDesc(productId).stream()
                .map(StockMovementResponse::from).toList();
    }

    private StockMovementResponse move(StockMovementRequest request, MovementType type) {
        Product product = productRepository.findByIdForUpdate(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + request.productId()));
        if (type == MovementType.ENTRY) {
            if (Integer.MAX_VALUE - product.getQuantity() < request.quantity()) {
                throw new BusinessException("La quantité totale dépasse la capacité autorisée.");
            }
            product.increaseStock(request.quantity());
        } else {
            if (request.quantity() > product.getQuantity()) {
                throw new BusinessException("Stock insuffisant pour effectuer cette sortie.");
            }
            product.decreaseStock(request.quantity());
        }
        StockMovement movement = movementRepository.save(new StockMovement(product, type,
                request.quantity(), request.description()));
        return StockMovementResponse.from(movement);
    }
}
