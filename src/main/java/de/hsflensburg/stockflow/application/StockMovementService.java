package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.MovementType;
import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockFlowException;
import de.hsflensburg.stockflow.domain.StockMovement;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class StockMovementService {

  private final ProductRepository products;
  private final StockMovementRepository movements;
  private final TransactionRunner transactions;
  private final Clock clock;

  public StockMovementService(
      ProductRepository products,
      StockMovementRepository movements,
      TransactionRunner transactions,
      Clock clock) {
    this.products = products;
    this.movements = movements;
    this.transactions = transactions;
    this.clock = clock;
  }

  public StockMovement bookReceipt(UUID productId, int quantity, String note) {
    return transactions.execute(() -> book(productId, quantity, note, MovementType.RECEIPT));
  }

  public StockMovement bookIssue(UUID productId, int quantity, String note) {
    return transactions.execute(() -> book(productId, quantity, note, MovementType.ISSUE));
  }

  private StockMovement book(UUID productId, int quantity, String note, MovementType type) {
    Product existing =
        products
            .findById(productId)
            .filter(Product::active)
            .orElseThrow(() -> new StockFlowException("Das aktive Produkt wurde nicht gefunden."));
    Instant now = Instant.now(clock);
    Product updated =
        type == MovementType.RECEIPT
            ? existing.receive(quantity, now)
            : existing.issue(quantity, now);
    StockMovement movement =
        StockMovement.create(productId, type, quantity, now, note, updated.currentStock());
    products.save(updated);
    return movements.save(movement);
  }
}
