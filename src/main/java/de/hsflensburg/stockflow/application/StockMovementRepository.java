package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.StockMovement;
import java.util.List;
import java.util.UUID;

public interface StockMovementRepository {
  StockMovement save(StockMovement movement);

  List<StockMovement> findByProduct(UUID productId);

  List<StockMovement> findAll();

  List<StockMovement> findRecent(int limit);
}
