package ma.emsi.stockflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import ma.emsi.stockflow.dto.ProductRequest;
import ma.emsi.stockflow.dto.ProductResponse;
import ma.emsi.stockflow.entity.Product;
import ma.emsi.stockflow.exception.DuplicateReferenceException;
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
}
