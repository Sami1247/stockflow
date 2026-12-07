package de.hsflensburg.stockflow.domain;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record Product(
    UUID id,
    String sku,
    String name,
    int minimumStock,
    int currentStock,
    boolean active,
    Instant createdAt,
    Instant updatedAt) {

  public Product {
    Objects.requireNonNull(id, "Product ID is required");
    sku = normalizeSku(sku);
    name = requireText(name, "Name");
    if (minimumStock < 0) {
      throw new StockFlowException("Der Mindestbestand darf nicht negativ sein.");
    }
    if (currentStock < 0) {
      throw new StockFlowException("Der Bestand darf nicht negativ sein.");
    }
    Objects.requireNonNull(createdAt, "Creation time is required");
    Objects.requireNonNull(updatedAt, "Update time is required");
  }

  public static Product create(String sku, String name, int minimumStock, Instant now) {
    return new Product(UUID.randomUUID(), sku, name, minimumStock, 0, true, now, now);
  }

  public Product updateDetails(String newSku, String newName, int newMinimumStock, Instant now) {
    return new Product(id, newSku, newName, newMinimumStock, currentStock, active, createdAt, now);
  }

  public Product receive(int quantity, Instant now) {
    requirePositive(quantity);
    return new Product(
        id, sku, name, minimumStock, Math.addExact(currentStock, quantity), active, createdAt, now);
  }

  public Product issue(int quantity, Instant now) {
    requirePositive(quantity);
    if (quantity > currentStock) {
      throw new StockFlowException(
          "Die Entnahmemenge überschreitet den verfügbaren Bestand von " + currentStock + ".");
    }
    return new Product(
        id, sku, name, minimumStock, currentStock - quantity, active, createdAt, now);
  }

  public Product countStock(int countedStock, Instant now) {
    if (countedStock < 0) {
      throw new StockFlowException("Der gezählte Bestand darf nicht negativ sein.");
    }
    return new Product(id, sku, name, minimumStock, countedStock, active, createdAt, now);
  }

  public Product archive(Instant now) {
    if (!active) {
      return this;
    }
    return new Product(id, sku, name, minimumStock, currentStock, false, createdAt, now);
  }

  private static String normalizeSku(String value) {
    String normalized = requireText(value, "Artikelnummer").toUpperCase(Locale.ROOT);
    if (normalized.length() > 80) {
      throw new StockFlowException("Die Artikelnummer darf höchstens 80 Zeichen enthalten.");
    }
    return normalized;
  }

  private static String requireText(String value, String field) {
    if (value == null || value.isBlank()) {
      throw new StockFlowException(field + " darf nicht leer sein.");
    }
    return value.trim();
  }

  private static void requirePositive(int quantity) {
    if (quantity <= 0) {
      throw new StockFlowException("Die Menge muss eine positive ganze Zahl sein.");
    }
  }
}

