package de.hsflensburg.stockflow.persistence;

import de.hsflensburg.stockflow.application.StockMovementRepository;
import de.hsflensburg.stockflow.domain.StockMovement;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
class StockMovementRepositoryAdapter implements StockMovementRepository {

  private final SpringDataStockMovementRepository repository;
  private final SpringDataProductRepository products;

  StockMovementRepositoryAdapter(
      SpringDataStockMovementRepository repository, SpringDataProductRepository products) {
    this.repository = repository;
    this.products = products;
  }

  @Override
  public StockMovement save(StockMovement movement) {
    ProductEntity product = products.getReferenceById(movement.productId());
    return repository.save(new StockMovementEntity(movement, product)).toDomain();
  }

  @Override
  public List<StockMovement> findByProduct(UUID productId) {
    return repository.findByProductIdOrderByOccurredAtDescIdDesc(productId).stream()
        .map(StockMovementEntity::toDomain)
        .toList();
  }

  @Override
  public List<StockMovement> findAll() {
    return repository.findAllByOrderByOccurredAtDescIdDesc().stream()
        .map(StockMovementEntity::toDomain)
        .toList();
  }

  @Override
  public List<StockMovement> findRecent(int limit) {
    return repository.findAllByOrderByOccurredAtDescIdDesc(PageRequest.of(0, limit)).stream()
        .map(StockMovementEntity::toDomain)
        .toList();
  }
}
