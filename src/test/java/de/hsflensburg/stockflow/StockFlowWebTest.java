package de.hsflensburg.stockflow;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.hsflensburg.stockflow.application.ProductQueryService;
import de.hsflensburg.stockflow.application.ProductService;
import de.hsflensburg.stockflow.application.StockMovementService;
import de.hsflensburg.stockflow.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StockFlowWebTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ProductService products;

  @Autowired private ProductQueryService queries;

  @Autowired private StockMovementService movements;

  @Test
  void productListAndCreateFormRender() throws Exception {
    mockMvc
        .perform(get("/products"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Dein Lager ist startklar")));

    mockMvc
        .perform(get("/products/new"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Produkt anlegen")));
  }

  @Test
  void createProductAndRenderItsHistoryPage() throws Exception {
    mockMvc
        .perform(
            post("/products")
                .param("sku", "SKU-WEB-1")
                .param("name", "Webprodukt")
                .param("minimumStock", "3"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrlPattern("/products/*"));

    Product product = queries.listActive("SKU-WEB-1").getFirst();
    movements.bookReceipt(product.id(), 4, "Webtest Zugang");

    mockMvc
        .perform(get("/products/" + product.id()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Bewegungsverlauf")))
        .andExpect(content().string(containsString("Inventur abgleichen")))
        .andExpect(content().string(containsString("Webtest Zugang")));
  }

  @Test
  void invalidProductFormShowsValidationMessage() throws Exception {
    mockMvc
        .perform(post("/products").param("sku", "").param("name", "").param("minimumStock", "-1"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Bitte gib eine Artikelnummer ein.")));
  }

  @Test
  void archivePageAndLowStockPageRender() throws Exception {
    Product product = products.createProduct("SKU-WEB-2", "Archivtest", 1);
    products.archiveProduct(product.id());

    mockMvc
        .perform(get("/products/archived"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Archivtest")));

    mockMvc
        .perform(get("/products/low-stock"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Niedrigbestand")));
  }

  @Test
  void sortingCanBeCombinedWithSearchAndLowStockFilter() throws Exception {
    Product alpha = products.createProduct("SKU-Z", "Alpha clamp", 5);
    Product beta = products.createProduct("SKU-M", "Beta clamp", 5);
    Product zeta = products.createProduct("SKU-A", "Zeta clamp", 5);
    Product other = products.createProduct("SKU-OTHER", "Gamma cable", 0);
    movements.bookReceipt(alpha.id(), 2, null);
    movements.bookReceipt(beta.id(), 2, null);
    movements.bookReceipt(zeta.id(), 4, null);
    movements.bookReceipt(other.id(), 8, null);

    String descending =
        mockMvc
            .perform(
                get("/products")
                    .param("q", "clamp")
                    .param("filter", "low-stock")
                    .param("sort", "stock-desc"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertProductOrder(descending, "Zeta clamp", "Alpha clamp", "Beta clamp");
    String productRows =
        descending.substring(descending.indexOf("<tbody>"), descending.indexOf("</tbody>"));
    assertFalse(productRows.contains("Gamma cable"));
    assertTrue(descending.contains("<input type=\"hidden\" name=\"q\" value=\"clamp\">"));
    assertTrue(descending.contains("<input type=\"hidden\" name=\"filter\" value=\"low-stock\">"));

    String ascending =
        mockMvc
            .perform(
                get("/products")
                    .param("q", "clamp")
                    .param("filter", "low-stock")
                    .param("sort", "stock-asc"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertProductOrder(ascending, "Alpha clamp", "Beta clamp", "Zeta clamp");

    String bySku =
        mockMvc
            .perform(
                get("/products")
                    .param("q", "clamp")
                    .param("filter", "low-stock")
                    .param("sort", "sku"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertProductOrder(bySku, "Zeta clamp", "Beta clamp", "Alpha clamp");
  }

  @Test
  void negativeStocktakeIsRejectedAndArchivedProductCannotBeCounted() throws Exception {
    Product product = products.createProduct("SKU-WEB-COUNT", "Inventur-Webtest", 1);
    movements.bookReceipt(product.id(), 5, "Startbestand");

    mockMvc
        .perform(
            post("/products/" + product.id() + "/stocktakes")
                .param("countedStock", "-1")
                .param("note", "Ungültige Zählung"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/products/" + product.id() + "#stocktake"));
    assertEquals(5, queries.product(product.id()).currentStock());
    assertEquals(1, queries.history(product.id()).size());

    products.archiveProduct(product.id());
    mockMvc
        .perform(
            post("/products/" + product.id() + "/stocktakes")
                .param("countedStock", "2")
                .param("note", "Archivierter Artikel"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/products/" + product.id() + "#stocktake"));
    assertEquals(5, queries.product(product.id()).currentStock());
    assertEquals(1, queries.history(product.id()).size());
  }

  @Test
  void validStocktakeIsVisibleInTheProductHistory() throws Exception {
    Product product = products.createProduct("SKU-WEB-COUNT-2", "Inventuranzeige", 1);
    movements.bookReceipt(product.id(), 5, "Startbestand");

    mockMvc
        .perform(
            post("/products/" + product.id() + "/stocktakes")
                .param("countedStock", "2")
                .param("note", "Zählung Lagerfach B"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/products/" + product.id() + "#stocktake"));

    mockMvc
        .perform(get("/products/" + product.id()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Inventurkorrektur")))
        .andExpect(content().string(containsString("Inventur: Zählung Lagerfach B")))
        .andExpect(content().string(containsString("−3")));
  }

  private static void assertProductOrder(String page, String... names) {
    int previousPosition = -1;
    for (String name : names) {
      int position = page.indexOf(name);
      assertTrue(position > previousPosition, name + " is out of order");
      previousPosition = position;
    }
  }
}

