package de.hsflensburg.stockflow.persistence;

import de.hsflensburg.stockflow.domain.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "products",
    uniqueConstraints = @UniqueConstraint(name = "uk_products_sku", columnNames = "sku"),
    indexes = {
      @Index(name = "idx_products_active_name", columnList = "active, name"),
      @Index(name = "idx_products_low_stock", columnList = "active, current_stock, minimum_stock")
    })
class ProductEntity {

  @Id private UUID id;

  @Column(nullable = false, length = 80)
  private String sku;

  @Column(nullable = false, length = 160)
  private String name;

  @Column(name = "minimum_stock", nullable = false)
  private int minimumStock;

  @Column(name = "current_stock", nullable = false)
  private int currentStock;

  @Column(nullable = false)
  private boolean active;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected ProductEntity() {}

  ProductEntity(Product product) {
    update(product);
  }

  void update(Product product) {
    id = product.id();
    sku = product.sku();
    name = product.name();
    minimumStock = product.minimumStock();
    currentStock = product.currentStock();
    active = product.active();
    createdAt = product.createdAt();
    updatedAt = product.updatedAt();
  }

  Product toDomain() {
    return new Product(id, sku, name, minimumStock, currentStock, active, createdAt, updatedAt);
  }

  UUID id() {
    return id;
  }
}
