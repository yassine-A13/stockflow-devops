package ma.emsi.stockflow.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "StockFlow API", version = "v1",
        description = "API REST de gestion des produits et des mouvements de stock."))
public class OpenApiConfig {
}
