package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockFlowException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

  private final ProductRepository products;
  private final Clock clock;

  public ProductService(ProductRepository products, Clock clock) {
    this.products = products;
    this.clock = clock;
  }

  public Product createProduct(String sku, String name, int minimumStock) {
    Product product = Product.create(sku, name, minimumStock, Instant.now(clock));
    ensureSkuAvailable(product.sku(), null);
    return products.save(product);
  }

  public Product updateProduct(UUID id, String sku, String name, int minimumStock) {
    Product existing = requireProduct(id);
    if (!existing.active()) {
      throw new StockFlowException("Archivierte Produkte können nicht bearbeitet werden.");
    }
    Product updated = existing.updateDetails(sku, name, minimumStock, Instant.now(clock));
    ensureSkuAvailable(updated.sku(), id);
    return products.save(updated);
  }

  public Product archiveProduct(UUID id) {
    Product existing = requireProduct(id);
    return products.save(existing.archive(Instant.now(clock)));
  }

  private Product requireProduct(UUID id) {
    return products
        .findById(id)
        .orElseThrow(() -> new StockFlowException("Das Produkt wurde nicht gefunden."));
  }

  private void ensureSkuAvailable(String sku, UUID currentProductId) {
    boolean isOwnedByAnotherProduct =
        products
            .findBySkuOwner(sku)
            .filter(ownerId -> !ownerId.equals(currentProductId))
            .isPresent();
    if (isOwnedByAnotherProduct) {
      throw new StockFlowException("Die Artikelnummer " + sku + " ist bereits vergeben.");
    }
  }
}
