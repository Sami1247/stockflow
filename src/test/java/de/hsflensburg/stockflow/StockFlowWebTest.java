package de.hsflensburg.stockflow;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
        .andExpect(content().string(containsString("Noch keine Produkte")));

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
}
