package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.MovementType;
import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockMovement;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CsvExportService {

  private static final String BOM = "\uFEFF";
  private final ProductQueryService queries;

  public CsvExportService(ProductQueryService queries) {
    this.queries = queries;
  }

  public byte[] products() {
    StringBuilder csv = new StringBuilder(BOM);
    row(csv, "Artikelnummer", "Produktname", "Bestand", "Mindestbestand", "Status");
    for (Product product : queries.allForExport()) {
      row(
          csv,
          text(product.sku()),
          text(product.name()),
          Integer.toString(product.currentStock()),
          Integer.toString(product.minimumStock()),
          product.active() ? "Aktiv" : "Archiviert");
    }
    return csv.toString().getBytes(StandardCharsets.UTF_8);
  }

  public byte[] movements() {
    Map<java.util.UUID, Product> products =
        queries.allForExport().stream().collect(Collectors.toMap(Product::id, Function.identity()));
    StringBuilder csv = new StringBuilder(BOM);
    row(
        csv,
        "Artikelnummer",
        "Produktname",
        "Bewegungsart",
        "Menge",
        "Zeitpunkt (UTC)",
        "Notiz",
        "Bestand danach");
    for (StockMovement movement : queries.allMovementsForExport()) {
      Product product = products.get(movement.productId());
      if (product == null) {
        continue;
      }
      row(
          csv,
          text(product.sku()),
          text(product.name()),
          movementName(movement.type()),
          signedQuantity(movement),
          movement.occurredAt().toString(),
          text(movement.note() == null ? "" : movement.note()),
          Integer.toString(movement.balanceAfter()));
    }
    return csv.toString().getBytes(StandardCharsets.UTF_8);
  }

  private static String movementName(MovementType type) {
    return switch (type) {
      case RECEIPT -> "Zugang";
      case ISSUE -> "Entnahme";
      case COUNT_UP -> "Inventurkorrektur (Erhöhung)";
      case COUNT_DOWN -> "Inventurkorrektur (Verringerung)";
    };
  }

  private static String signedQuantity(StockMovement movement) {
    return switch (movement.type()) {
      case RECEIPT, COUNT_UP -> Integer.toString(movement.quantity());
      case ISSUE, COUNT_DOWN -> Integer.toString(-movement.quantity());
    };
  }

  private static String text(String value) {
    if (value == null || value.isEmpty()) {
      return "";
    }
    String first = value.stripLeading();
    if (!first.isEmpty() && "=+-@".indexOf(first.charAt(0)) >= 0) {
      return "'" + value;
    }
    return value;
  }

  private static void row(StringBuilder csv, String... values) {
    for (int i = 0; i < values.length; i++) {
      if (i > 0) {
        csv.append(';');
      }
      csv.append('"').append(values[i].replace("\"", "\"\"")).append('"');
    }
    csv.append("\r\n");
  }
}
