package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.MovementType;
import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockFlowException;
import de.hsflensburg.stockflow.domain.StockMovement;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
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

  public Optional<StockMovement> reconcileCount(UUID productId, int countedStock, String note) {
    return transactions.execute(
        () -> {
          Product existing =
              products
                  .findById(productId)
                  .filter(Product::active)
                  .orElseThrow(
                      () -> new StockFlowException("Das aktive Produkt wurde nicht gefunden."));
          if (countedStock < 0) {
            throw new StockFlowException("Der gezählte Bestand darf nicht negativ sein.");
          }
          int difference = countedStock - existing.currentStock();
          if (difference == 0) {
            return Optional.empty();
          }
          Instant now = Instant.now(clock);
          Product updated = existing.countStock(countedStock, now);
          MovementType type = difference > 0 ? MovementType.COUNT_UP : MovementType.COUNT_DOWN;
          String movementNote =
              note == null || note.isBlank() ? "Inventur" : "Inventur: " + note.trim();
          StockMovement movement =
              StockMovement.create(
                  productId, type, Math.abs(difference), now, movementNote, updated.currentStock());
          products.save(updated);
          return Optional.of(movements.save(movement));
        });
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

