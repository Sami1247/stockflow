package de.hsflensburg.stockflow.config;

import de.hsflensburg.stockflow.application.ProductQueryService;
import de.hsflensburg.stockflow.application.ProductService;
import de.hsflensburg.stockflow.application.StockMovementService;
import de.hsflensburg.stockflow.application.TransactionRunner;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
@ConditionalOnProperty(name = "stockflow.demo-data.enabled", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {

  private final ProductQueryService queries;
  private final ProductService products;
  private final StockMovementService movements;
  private final TransactionRunner transactions;

  public DemoDataInitializer(
      ProductQueryService queries,
      ProductService products,
      StockMovementService movements,
      TransactionRunner transactions) {
    this.queries = queries;
    this.products = products;
    this.movements = movements;
    this.transactions = transactions;
  }

  @Override
  public void run(ApplicationArguments args) {
    transactions.execute(
        () -> {
          initializeIfEmpty();
          return null;
        });
  }

  private void initializeIfEmpty() {
    if (!queries.listActive(null).isEmpty() || !queries.archived().isEmpty()) {
      return;
    }

    List<DemoProduct> demoProducts =
        List.of(
            new DemoProduct("RAD-SCHLAUCH-28", "Schlauch 28 Zoll (Presta)", 5, 3),
            new DemoProduct("RAD-BREMSBELAG", "Bremsbeläge Scheibenbremse", 6, 12),
            new DemoProduct("RAD-KETTE-9F", "Fahrradkette 9-fach", 4, 4),
            new DemoProduct("RAD-BREMSZUG", "Bremszug Edelstahl", 8, 18),
            new DemoProduct("RAD-LICHTSET", "LED-Lichtset USB", 4, 6),
            new DemoProduct("RAD-SCHLAUCH-26", "Schlauch 26 Zoll (Auto)", 2, 0),
            new DemoProduct("RAD-KETTENOL", "Kettenöl 100 ml", 3, 9));

    for (DemoProduct demoProduct : demoProducts) {
      var product =
          products.createProduct(
              demoProduct.sku(), demoProduct.name(), demoProduct.minimumStock());
      if (demoProduct.stock() > 0) {
        movements.bookReceipt(
            product.id(), demoProduct.stock(), "Beispielbestand · FjordRad Werkstatt");
      }
    }
  }

  private record DemoProduct(String sku, String name, int minimumStock, int stock) {}
}
