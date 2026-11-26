package de.hsflensburg.stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import de.hsflensburg.stockflow.application.ProductQueryService;
import de.hsflensburg.stockflow.application.ProductService;
import de.hsflensburg.stockflow.application.StockMovementService;
import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockMovement;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StockFlowHistoryOrderingTest {

  @Autowired private ProductService products;

  @Autowired private ProductQueryService queries;

  @Autowired private StockMovementService movements;

  @Test
  void equalTimestampsUseMovementIdAsStableSecondarySort() {
    Product product = products.createProduct("SKU-ORDER", "Sortierartikel", 0);
    movements.bookReceipt(product.id(), 8, "Erster Zugang");
    movements.bookIssue(product.id(), 2, "Entnahme mit gleichem Zeitstempel");

    List<StockMovement> firstRead = queries.history(product.id());
    List<StockMovement> secondRead = queries.history(product.id());

    assertEquals(firstRead.size(), 2);
    assertEquals(firstRead.get(0).occurredAt(), firstRead.get(1).occurredAt());
    assertNotEquals(firstRead.get(0).id(), firstRead.get(1).id());
    assertEquals(
        firstRead.stream().map(StockMovement::id).toList(),
        secondRead.stream().map(StockMovement::id).toList());
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class FixedTimeConfiguration {

    @Bean
    @Primary
    Clock fixedClock() {
      return Clock.fixed(Instant.parse("2026-11-26T12:00:00Z"), ZoneOffset.UTC);
    }
  }
}
