package de.hsflensburg.stockflow.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record StockMovement(
    UUID id,
    UUID productId,
    MovementType type,
    int quantity,
    Instant occurredAt,
    String note,
    int balanceAfter) {

  public StockMovement {
    Objects.requireNonNull(id, "Movement ID is required");
    Objects.requireNonNull(productId, "Product ID is required");
    Objects.requireNonNull(type, "Movement type is required");
    Objects.requireNonNull(occurredAt, "Movement time is required");
    if (quantity <= 0) {
      throw new StockFlowException("Die Bewegungsmenge muss positiv sein.");
    }
    if (balanceAfter < 0) {
      throw new StockFlowException("Der resultierende Bestand darf nicht negativ sein.");
    }
    note = note == null || note.isBlank() ? null : note.trim();
  }

  public static StockMovement create(
      UUID productId,
      MovementType type,
      int quantity,
      Instant occurredAt,
      String note,
      int balanceAfter) {
    return new StockMovement(
        UUID.randomUUID(), productId, type, quantity, occurredAt, note, balanceAfter);
  }
}
