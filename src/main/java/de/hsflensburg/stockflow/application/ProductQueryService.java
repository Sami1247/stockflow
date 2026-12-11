package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockFlowException;
import de.hsflensburg.stockflow.domain.StockMovement;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProductQueryService {

  private final ProductRepository products;
  private final StockMovementRepository movements;

  public ProductQueryService(ProductRepository products, StockMovementRepository movements) {
    this.products = products;
    this.movements = movements;
  }

  public List<Product> listActive(String query) {
    return query == null || query.isBlank()
        ? products.findActive()
        : products.searchActive(query.trim());
  }

  public List<Product> lowStock() {
    return products.findLowStock();
  }

  public List<Product> archived() {
    return products.findArchived();
  }

  public List<Product> allForExport() {
    return java.util.stream.Stream.concat(
            products.findActive().stream(), products.findArchived().stream())
        .sorted(Comparator.comparing(Product::sku))
        .toList();
  }

  public List<StockMovement> allMovementsForExport() {
    return movements.findAll();
  }

  public Product product(UUID id) {
    return products
        .findById(id)
        .orElseThrow(() -> new StockFlowException("Das Produkt wurde nicht gefunden."));
  }

  public List<StockMovement> history(UUID id) {
    product(id);
    return movements.findByProduct(id);
  }

  public List<RecentStockMovement> recentMovements(int limit) {
    return movements.findRecent(limit).stream()
        .map(movement -> new RecentStockMovement(movement, product(movement.productId())))
        .toList();
  }
}
