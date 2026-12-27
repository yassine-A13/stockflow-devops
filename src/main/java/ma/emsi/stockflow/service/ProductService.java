package ma.emsi.stockflow.service;

import java.util.List;
import java.util.Locale;
import ma.emsi.stockflow.dto.ProductRequest;
import ma.emsi.stockflow.dto.ProductResponse;
import ma.emsi.stockflow.dto.ProductUpdateRequest;
import ma.emsi.stockflow.entity.Product;
import ma.emsi.stockflow.exception.DuplicateReferenceException;
import ma.emsi.stockflow.exception.ResourceNotFoundException;
import ma.emsi.stockflow.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    public ProductResponse findById(Long id) {
        return ProductResponse.from(getProduct(id));
    }

    public List<ProductResponse> search(String name) {
        return productRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name).stream()
                .map(ProductResponse::from).toList();
    }

    public List<ProductResponse> findLowStock() {
        return productRepository.findLowStockProducts().stream().map(ProductResponse::from).toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        String reference = normalizeReference(request.reference());
        if (productRepository.existsByReferenceIgnoreCase(reference)) {
            throw new DuplicateReferenceException(reference);
        }
        Product product = new Product(request.name().trim(), clean(request.description()), reference,
                request.purchasePrice(), request.sellingPrice(), request.quantity(), request.minimumStock());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductUpdateRequest request) {
        Product product = getProduct(id);
        String reference = normalizeReference(request.reference());
        if (productRepository.existsByReferenceIgnoreCaseAndIdNot(reference, id)) {
            throw new DuplicateReferenceException(reference);
        }
        product.update(request.name().trim(), clean(request.description()), reference,
                request.purchasePrice(), request.sellingPrice(), request.minimumStock());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = getProduct(id);
        productRepository.delete(product);
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String normalizeReference(String reference) {
        return reference.trim().toUpperCase(Locale.ROOT);
    }
}
