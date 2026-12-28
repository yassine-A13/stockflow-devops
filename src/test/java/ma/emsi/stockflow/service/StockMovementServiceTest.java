package ma.emsi.stockflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import ma.emsi.stockflow.dto.StockMovementRequest;
import ma.emsi.stockflow.dto.StockMovementResponse;
import ma.emsi.stockflow.entity.MovementType;
import ma.emsi.stockflow.entity.Product;
import ma.emsi.stockflow.entity.StockMovement;
import ma.emsi.stockflow.exception.BusinessException;
import ma.emsi.stockflow.exception.ResourceNotFoundException;
import ma.emsi.stockflow.repository.ProductRepository;
import ma.emsi.stockflow.repository.StockMovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private StockMovementRepository movementRepository;

    private StockMovementService service;
    private Product product;

    @BeforeEach
    void setUp() {
        service = new StockMovementService(productRepository, movementRepository);
        product = new Product("Souris", null, "MOU-001", BigDecimal.TEN, BigDecimal.valueOf(20), 8, 2);
    }

    @Test
    void entryIncreasesQuantityAndRecordsMovement() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(movementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StockMovementResponse response = service.entry(new StockMovementRequest(1L, 5, "Réception"));

        assertEquals(13, product.getQuantity());
        assertEquals(MovementType.ENTRY, response.type());
        verify(movementRepository).save(any(StockMovement.class));
    }

    @Test
    void exitDecreasesQuantityWhenEnoughStockExists() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(movementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StockMovementResponse response = service.exit(new StockMovementRequest(1L, 3, "Vente"));

        assertEquals(5, product.getQuantity());
        assertEquals(MovementType.EXIT, response.type());
    }

    @Test
    void exitRejectsInsufficientStockWithoutRecordingMovement() {
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        assertThrows(BusinessException.class,
                () -> service.exit(new StockMovementRequest(1L, 9, "Vente")));

        assertEquals(8, product.getQuantity());
        org.mockito.Mockito.verifyNoInteractions(movementRepository);
    }

    @Test
    void entryRejectsIntegerOverflowWithoutRecordingMovement() {
        Product fullProduct = new Product("Souris", null, "MOU-002", BigDecimal.TEN,
                BigDecimal.valueOf(20), Integer.MAX_VALUE, 2);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fullProduct));

        assertThrows(BusinessException.class,
                () -> service.entry(new StockMovementRequest(1L, 1, "Réception")));

        assertEquals(Integer.MAX_VALUE, fullProduct.getQuantity());
        org.mockito.Mockito.verifyNoInteractions(movementRepository);
    }

    @Test
    void entryRejectsUnknownProduct() {
        when(productRepository.findByIdForUpdate(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.entry(new StockMovementRequest(404L, 1, "Réception")));
        org.mockito.Mockito.verifyNoInteractions(movementRepository);
    }
}
