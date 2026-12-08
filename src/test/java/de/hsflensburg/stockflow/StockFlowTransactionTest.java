package de.hsflensburg.stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.hsflensburg.stockflow.application.ProductQueryService;
import de.hsflensburg.stockflow.application.ProductService;
import de.hsflensburg.stockflow.application.StockMovementRepository;
import de.hsflensburg.stockflow.application.StockMovementService;
import de.hsflensburg.stockflow.domain.Product;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class StockFlowTransactionTest {

  private static final AtomicBoolean FAIL_NEXT_SAVE = new AtomicBoolean();

  @Autowired private ProductService products;

  @Autowired private ProductQueryService queries;

  @Autowired private StockMovementService movements;

  @AfterEach
  void resetFailureSwitch() {
    FAIL_NEXT_SAVE.set(false);
  }

  @Test
  void failedMovementSaveRollsBackTheProductBalanceUpdate() {
    Product product = products.createProduct("SKU-TX-1", "Transaktionstest", 0);
    FAIL_NEXT_SAVE.set(true);

    assertThrows(
        IllegalStateException.class,
        () -> movements.bookReceipt(product.id(), 8, "muss zurückrollen"));

    assertEquals(0, queries.product(product.id()).currentStock());
    assertEquals(0, queries.history(product.id()).size());
  }

  @Test
  void failedStocktakeMovementSaveRollsBackTheCountedBalance() {
    Product product = products.createProduct("SKU-TX-2", "Inventurtransaktion", 0);
    movements.bookReceipt(product.id(), 8, "Startbestand");
    FAIL_NEXT_SAVE.set(true);

    assertThrows(
        IllegalStateException.class, () -> movements.reconcileCount(product.id(), 3, "Zählung"));

    assertEquals(8, queries.product(product.id()).currentStock());
    assertEquals(1, queries.history(product.id()).size());
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class FailureConfiguration {

    @Bean
    @Primary
    StockMovementRepository failingMovementRepository(
        @Qualifier("stockMovementRepositoryAdapter") StockMovementRepository delegate) {
      return new StockMovementRepository() {
        @Override
        public de.hsflensburg.stockflow.domain.StockMovement save(
            de.hsflensburg.stockflow.domain.StockMovement movement) {
          if (FAIL_NEXT_SAVE.compareAndSet(true, false)) {
            throw new IllegalStateException("Simulierter Persistenzfehler");
          }
          return delegate.save(movement);
        }

        @Override
        public List<de.hsflensburg.stockflow.domain.StockMovement> findByProduct(UUID productId) {
          return delegate.findByProduct(productId);
        }

        @Override
        public List<de.hsflensburg.stockflow.domain.StockMovement> findAll() {
          return delegate.findAll();
        }

        @Override
        public List<de.hsflensburg.stockflow.domain.StockMovement> findRecent(int limit) {
          return delegate.findRecent(limit);
        }
      };
    }
  }
}

