package de.hsflensburg.stockflow.persistence;

import de.hsflensburg.stockflow.domain.MovementType;
import de.hsflensburg.stockflow.domain.StockMovement;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "stock_movements",
    indexes =
        @Index(name = "idx_movements_product_time", columnList = "product_id, occurred_at, id"))
class StockMovementEntity {

  @Id private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "product_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_movements_product"))
  private ProductEntity product;

  @Column(name = "product_id", nullable = false, insertable = false, updatable = false)
  private UUID productId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private MovementType type;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "occurred_at", nullable = false)
  private Instant occurredAt;

  @Column(length = 500)
  private String note;

  @Column(name = "balance_after", nullable = false)
  private int balanceAfter;

  protected StockMovementEntity() {}

  StockMovementEntity(StockMovement movement, ProductEntity product) {
    id = movement.id();
    this.product = product;
    productId = movement.productId();
    type = movement.type();
    quantity = movement.quantity();
    occurredAt = movement.occurredAt();
    note = movement.note();
    balanceAfter = movement.balanceAfter();
  }

  StockMovement toDomain() {
    return new StockMovement(id, productId, type, quantity, occurredAt, note, balanceAfter);
  }
}

