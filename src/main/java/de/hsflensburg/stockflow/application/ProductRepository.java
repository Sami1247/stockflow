package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
  Optional<Product> findById(UUID id);

  boolean existsBySku(String sku);

  Optional<UUID> findBySkuOwner(String sku);

  List<Product> findActive();

  List<Product> findArchived();

  List<Product> searchActive(String query);

  List<Product> findLowStock();

  Product save(Product product);
}
