package de.hsflensburg.stockflow.persistence;

import de.hsflensburg.stockflow.application.ProductRepository;
import de.hsflensburg.stockflow.domain.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class ProductRepositoryAdapter implements ProductRepository {

  private final SpringDataProductRepository repository;

  ProductRepositoryAdapter(SpringDataProductRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<Product> findById(UUID id) {
    return repository.findById(id).map(ProductEntity::toDomain);
  }

  @Override
  public Optional<UUID> findBySkuOwner(String sku) {
    return repository.findBySkuIgnoreCase(sku).map(ProductEntity::id);
  }

  @Override
  public boolean existsBySku(String sku) {
    return repository.findBySkuIgnoreCase(sku).isPresent();
  }

  @Override
  public List<Product> findActive() {
    return repository.findByActiveTrueOrderByNameAsc().stream()
        .map(ProductEntity::toDomain)
        .toList();
  }

  @Override
  public List<Product> findArchived() {
    return repository.findByActiveFalseOrderByNameAsc().stream()
        .map(ProductEntity::toDomain)
        .toList();
  }

  @Override
  public List<Product> searchActive(String query) {
    return repository.searchActive(query).stream().map(ProductEntity::toDomain).toList();
  }

  @Override
  public List<Product> findLowStock() {
    return repository.findLowStock().stream().map(ProductEntity::toDomain).toList();
  }

  @Override
  public Product save(Product product) {
    ProductEntity entity =
        repository.findById(product.id()).orElseGet(() -> new ProductEntity(product));
    entity.update(product);
    return repository.save(entity).toDomain();
  }
}
