package de.hsflensburg.stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.hsflensburg.stockflow.application.ProductQueryService;
import de.hsflensburg.stockflow.application.ProductService;
import de.hsflensburg.stockflow.application.StockMovementService;
import de.hsflensburg.stockflow.domain.MovementType;
import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockFlowException;
import de.hsflensburg.stockflow.domain.StockMovement;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StockFlowIntegrationTest {

  @Autowired private ProductService products;

  @Autowired private ProductQueryService queries;

  @Autowired private StockMovementService movements;

  @Test
  void receiptAndIssueKeepProductAndMovementHistoryConsistent() {
    Product product = products.createProduct("SKU-100", "Kupferkabel", 5);

    StockMovement receipt = movements.bookReceipt(product.id(), 12, "Erstlieferung");
    StockMovement issue = movements.bookIssue(product.id(), 3, "Materialausgabe");

    assertEquals(9, queries.product(product.id()).currentStock());
    assertEquals(9, issue.balanceAfter());
    assertEquals(12, receipt.balanceAfter());
    List<StockMovement> history = queries.history(product.id());
    assertEquals(2, history.size());
    assertTrue(history.stream().anyMatch(movement -> movement.id().equals(receipt.id())));
    assertTrue(history.stream().anyMatch(movement -> movement.id().equals(issue.id())));
  }

  @Test
  void rejectedIssueDoesNotChangeStockOrHistory() {
    Product product = products.createProduct("SKU-200", "Kabelbinder", 2);
    movements.bookReceipt(product.id(), 4, null);

    assertThrows(StockFlowException.class, () -> movements.bookIssue(product.id(), 5, null));

    assertEquals(4, queries.product(product.id()).currentStock());
    assertEquals(1, queries.history(product.id()).size());
  }

  @Test
  void searchIsCaseInsensitiveAndLowStockIncludesTheBoundary() {
    Product low = products.createProduct("SKU-300", "Kupferkabel", 5);
    Product enough = products.createProduct("SKU-400", "Kabelbinder", 5);
    movements.bookReceipt(enough.id(), 6, null);

    assertEquals(List.of(low), queries.listActive("KUPFER"));
    assertTrue(queries.lowStock().stream().anyMatch(item -> item.id().equals(low.id())));
    assertFalse(queries.lowStock().stream().anyMatch(item -> item.id().equals(enough.id())));
  }

  @Test
  void duplicateSkuIsRejectedWithoutChangingTheExistingProduct() {
    Product existing = products.createProduct("sku-500", "Relais", 2);

    assertThrows(
        StockFlowException.class, () -> products.createProduct("SKU-500", "Anderes Relais", 8));

    assertEquals("Relais", queries.product(existing.id()).name());
    assertEquals(0, queries.product(existing.id()).currentStock());
  }

  @Test
  void archivedProductKeepsHistoryAndItsSkuReserved() {
    Product product = products.createProduct("SKU-600", "Archivartikel", 1);
    movements.bookReceipt(product.id(), 7, "Bestand vor Archivierung");

    products.archiveProduct(product.id());

    assertTrue(queries.listActive(null).stream().noneMatch(item -> item.id().equals(product.id())));
    assertTrue(queries.archived().stream().anyMatch(item -> item.id().equals(product.id())));
    assertEquals(1, queries.history(product.id()).size());
    assertThrows(
        StockFlowException.class, () -> products.createProduct("SKU-600", "Neue Verwendung", 0));
  }

  @Test
  void editingProductDetailsDoesNotChangeStockOrMovementHistory() {
    Product product = products.createProduct("SKU-700", "Originalname", 2);
    movements.bookReceipt(product.id(), 11, "Bestand bleibt erhalten");

    products.updateProduct(product.id(), "SKU-700", "Neuer Name", 5);

    Product updated = queries.product(product.id());
    assertEquals("Neuer Name", updated.name());
    assertEquals(5, updated.minimumStock());
    assertEquals(11, updated.currentStock());
    assertEquals(1, queries.history(product.id()).size());
  }

  @Test
  void stocktakeReconciliationStoresIncreaseAndDecreaseAsMovements() {
    Product product = products.createProduct("SKU-COUNT-1", "Inventurartikel", 2);
    movements.bookReceipt(product.id(), 10, "Startbestand");

    StockMovement increase =
        movements.reconcileCount(product.id(), 13, "Zählung Regal A").orElseThrow();
    StockMovement decrease =
        movements.reconcileCount(product.id(), 9, "Zählung Regal A").orElseThrow();

    assertEquals(9, queries.product(product.id()).currentStock());
    assertEquals(MovementType.COUNT_UP, increase.type());
    assertEquals(3, increase.quantity());
    assertEquals(13, increase.balanceAfter());
    assertEquals("Inventur: Zählung Regal A", increase.note());
    assertEquals(MovementType.COUNT_DOWN, decrease.type());
    assertEquals(4, decrease.quantity());
    assertEquals(9, decrease.balanceAfter());
    assertEquals(3, queries.history(product.id()).size());
  }

  @Test
  void stocktakeWithoutDifferenceDoesNotCreateAMovement() {
    Product product = products.createProduct("SKU-COUNT-2", "Stimmiger Artikel", 2);
    movements.bookReceipt(product.id(), 5, null);

    assertTrue(movements.reconcileCount(product.id(), 5, "Zählung").isEmpty());

    assertEquals(5, queries.product(product.id()).currentStock());
    assertEquals(1, queries.history(product.id()).size());
  }

  @Test
  void invalidOrArchivedStocktakeDoesNotChangeStockOrHistory() {
    Product product = products.createProduct("SKU-COUNT-3", "Geschützter Artikel", 1);
    movements.bookReceipt(product.id(), 5, null);

    assertThrows(StockFlowException.class, () -> movements.reconcileCount(product.id(), -1, null));
    products.archiveProduct(product.id());
    assertThrows(StockFlowException.class, () -> movements.reconcileCount(product.id(), 2, null));

    assertEquals(5, queries.product(product.id()).currentStock());
    assertEquals(1, queries.history(product.id()).size());
  }

  @Test
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  void historyCanBeReadAfterTheMovementTransactionHasEnded() {
    Product product = products.createProduct("SKU-DETACHED-HISTORY", "Historienprodukt", 2);
    movements.bookReceipt(product.id(), 7, "Nach Transaktion sichtbar");

    assertEquals("Nach Transaktion sichtbar", queries.history(product.id()).getFirst().note());
  }
}

