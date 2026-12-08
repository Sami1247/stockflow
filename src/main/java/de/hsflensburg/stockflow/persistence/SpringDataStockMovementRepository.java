package de.hsflensburg.stockflow.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataStockMovementRepository extends JpaRepository<StockMovementEntity, UUID> {

  List<StockMovementEntity> findByProductIdOrderByOccurredAtDescIdDesc(UUID productId);

  List<StockMovementEntity> findAllByOrderByOccurredAtDescIdDesc(Pageable pageable);

  List<StockMovementEntity> findAllByOrderByOccurredAtDescIdDesc();
}
