package ma.emsi.stockflow.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import ma.emsi.stockflow.entity.Product;
import ma.emsi.stockflow.repository.ProductRepository;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Starts the application on an empty PostgreSQL database. The context only loads if the
 * migrations run and Hibernate validates the entities against the resulting schema.
 * Skipped where Docker is unavailable, such as inside the image build.
 */
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@Testcontainers(disabledWithoutDocker = true)
class DatabaseMigrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private Flyway flyway;

    @Autowired
    private ProductRepository products;

    @Test
    void migrationsMatchTheEntities() {
        assertThat(flyway.info().applied()).isNotEmpty();
        assertThat(flyway.info().pending()).isEmpty();

        Product saved = products.saveAndFlush(new Product("Clavier", "USB", "CLAV-001",
                new BigDecimal("450.00"), new BigDecimal("650.00"), 10, 3));

        assertThat(products.findById(saved.getId())).isPresent();
    }
}
