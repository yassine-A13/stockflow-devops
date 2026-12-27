package ma.emsi.stockflow.controller;

import jakarta.validation.Valid;
import java.util.List;
import ma.emsi.stockflow.dto.StockMovementRequest;
import ma.emsi.stockflow.dto.StockMovementResponse;
import ma.emsi.stockflow.service.StockMovementService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {

    private final StockMovementService movementService;

    public StockMovementController(StockMovementService movementService) {
        this.movementService = movementService;
    }

    @PostMapping("/entry")
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovementResponse entry(@Valid @RequestBody StockMovementRequest request) {
        return movementService.entry(request);
    }

    @PostMapping("/exit")
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovementResponse exit(@Valid @RequestBody StockMovementRequest request) {
        return movementService.exit(request);
    }

    @GetMapping
    public List<StockMovementResponse> findAll() { return movementService.findAll(); }

    @GetMapping("/product/{productId}")
    public List<StockMovementResponse> findByProduct(@PathVariable Long productId) {
        return movementService.findByProduct(productId);
    }
}
