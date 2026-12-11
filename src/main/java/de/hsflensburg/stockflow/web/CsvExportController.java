package de.hsflensburg.stockflow.web;

import de.hsflensburg.stockflow.application.CsvExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CsvExportController {

  private static final MediaType CSV_UTF8 =
      new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8);
  private final CsvExportService exports;

  public CsvExportController(CsvExportService exports) {
    this.exports = exports;
  }

  @GetMapping("/exports/products.csv")
  public ResponseEntity<byte[]> products() {
    return download("stockflow-produktbestand.csv", exports.products());
  }

  @GetMapping("/exports/movements.csv")
  public ResponseEntity<byte[]> movements() {
    return download("stockflow-bewegungshistorie.csv", exports.movements());
  }

  private static ResponseEntity<byte[]> download(String filename, byte[] content) {
    return ResponseEntity.ok()
        .contentType(CSV_UTF8)
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .body(content);
  }
}
