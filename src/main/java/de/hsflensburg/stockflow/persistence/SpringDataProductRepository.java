package de.hsflensburg.stockflow.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataProductRepository extends JpaRepository<ProductEntity, UUID> {

  Optional<ProductEntity> findBySkuIgnoreCase(String sku);

  List<ProductEntity> findByActiveTrueOrderByNameAsc();

  List<ProductEntity> findByActiveFalseOrderByNameAsc();

  @Query(
      "select p from ProductEntity p where p.active = true and "
          + "(lower(p.sku) like lower(concat('%', :query, '%')) "
          + "or lower(p.name) like lower(concat('%', :query, '%'))) order by p.name asc")
  List<ProductEntity> searchActive(@Param("query") String query);

  @Query(
      "select p from ProductEntity p where p.active = true "
          + "and p.currentStock <= p.minimumStock order by p.name asc")
  List<ProductEntity> findLowStock();
}
