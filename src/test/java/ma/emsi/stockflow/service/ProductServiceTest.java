package ma.emsi.stockflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import ma.emsi.stockflow.dto.ProductRequest;
import ma.emsi.stockflow.dto.ProductResponse;
import ma.emsi.stockflow.dto.ProductUpdateRequest;
import ma.emsi.stockflow.entity.Product;
import ma.emsi.stockflow.exception.DuplicateReferenceException;
import ma.emsi.stockflow.exception.ResourceNotFoundException;
import ma.emsi.stockflow.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(productRepository);
    }

    @Test
    void createSavesProductWithTrimmedText() {
        ProductRequest request = new ProductRequest(" Souris ", "", " REF-1 ", BigDecimal.TEN,
                BigDecimal.valueOf(20), 4, 1);
        when(productRepository.existsByReferenceIgnoreCase("REF-1")).thenReturn(false);
        when(productRepository.save(org.mockito.ArgumentMatchers.any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = service.create(request);

        assertEquals("Souris", response.name());
        assertEquals("REF-1", response.reference());
        assertEquals(4, response.quantity());
    }

    @Test
    void createRejectsDuplicateReference() {
        when(productRepository.existsByReferenceIgnoreCase("REF-1")).thenReturn(true);
        ProductRequest request = new ProductRequest("Souris", null, "REF-1", BigDecimal.TEN,
                BigDecimal.valueOf(20), 0, 0);

        assertThrows(DuplicateReferenceException.class, () -> service.create(request));
        verify(productRepository).existsByReferenceIgnoreCase("REF-1");
    }

    @Test
    void updateChangesDetailsAndKeepsQuantityOutOfTheUpdate() {
        Product product = new Product("Souris", "USB", "REF-1", BigDecimal.TEN,
                BigDecimal.valueOf(20), 4, 1);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.existsByReferenceIgnoreCaseAndIdNot("REF-2", 1L)).thenReturn(false);
        when(productRepository.save(product)).thenReturn(product);

        ProductResponse response = service.update(1L, new ProductUpdateRequest(" Souris Pro ", null,
                " ref-2 ", BigDecimal.valueOf(12), BigDecimal.valueOf(25), 2));

        assertEquals("Souris Pro", response.name());
        assertEquals("REF-2", response.reference());
        assertEquals(4, response.quantity());
        assertEquals(2, response.minimumStock());
    }

    @Test
    void findByIdRejectsUnknownProduct() {
        when(productRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(404L));
    }
}
