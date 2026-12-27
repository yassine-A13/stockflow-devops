package ma.emsi.stockflow.controller;

import jakarta.validation.Valid;
import java.util.List;
import ma.emsi.stockflow.dto.ProductRequest;
import ma.emsi.stockflow.dto.ProductResponse;
import ma.emsi.stockflow.dto.ProductUpdateRequest;
import ma.emsi.stockflow.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> findAll() { return productService.findAll(); }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable Long id) { return productService.findById(id); }

    @GetMapping("/search")
    public List<ProductResponse> search(@RequestParam String name) { return productService.search(name); }

    @GetMapping("/low-stock")
    public List<ProductResponse> lowStock() { return productService.findLowStock(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) { return productService.create(request); }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { productService.delete(id); }
}
