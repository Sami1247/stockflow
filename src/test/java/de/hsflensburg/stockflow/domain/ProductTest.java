package de.hsflensburg.stockflow.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ProductTest {

  private static final Instant NOW = Instant.parse("2026-11-26T12:00:00Z");

  @Test
  void newProductStartsWithZeroStockAndNormalizesSku() {
    Product product = Product.create(" sku-100 ", "Kupferkabel", 5, NOW);

    assertEquals("SKU-100", product.sku());
    assertEquals(0, product.currentStock());
  }

  @Test
  void receiptIncreasesStockByExactlyTheQuantity() {
    Product product = Product.create("SKU-100", "Kupferkabel", 5, NOW).receive(12, NOW);

    assertEquals(12, product.currentStock());
  }

  @Test
  void issueCannotMakeStockNegative() {
    Product product = Product.create("SKU-100", "Kupferkabel", 5, NOW).receive(3, NOW);

    assertThrows(StockFlowException.class, () -> product.issue(4, NOW));
    assertEquals(3, product.currentStock());
  }

  @Test
  void zeroAndNegativeMovementQuantitiesAreRejected() {
    Product product = Product.create("SKU-100", "Kupferkabel", 5, NOW);

    assertThrows(StockFlowException.class, () -> product.receive(0, NOW));
    assertThrows(StockFlowException.class, () -> product.issue(-1, NOW));
    assertEquals(0, product.currentStock());
  }

  @Test
  void requiredProductFieldsAndNegativeMinimumStockAreRejected() {
    assertThrows(StockFlowException.class, () -> Product.create(" ", "Kupferkabel", 0, NOW));
    assertThrows(StockFlowException.class, () -> Product.create("SKU-101", " ", 0, NOW));
    assertThrows(StockFlowException.class, () -> Product.create("SKU-102", "Kupferkabel", -1, NOW));
  }

  @Test
  void detailsCanBeChangedWithoutChangingStockOrCreationTime() {
    Product original = Product.create("SKU-100", "Kupferkabel", 5, NOW).receive(10, NOW);
    Instant later = NOW.plusSeconds(60);

    Product updated = original.updateDetails("SKU-100", "Kupferkabel rot", 7, later);

    assertEquals(10, updated.currentStock());
    assertEquals(NOW, updated.createdAt());
    assertEquals(later, updated.updatedAt());
    assertEquals("Kupferkabel rot", updated.name());
  }

  @Test
  void archiveChangesOnlyTheActiveFlag() {
    Product product = Product.create("SKU-100", "Kupferkabel", 5, NOW).archive(NOW.plusSeconds(5));

    assertFalse(product.active());
    assertEquals(0, product.currentStock());
  }
}
