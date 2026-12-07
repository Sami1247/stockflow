package de.hsflensburg.stockflow.web;

import de.hsflensburg.stockflow.application.ProductQueryService;
import de.hsflensburg.stockflow.application.ProductService;
import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockFlowException;
import jakarta.validation.Valid;
import java.util.Comparator;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductController {

  private final ProductService productService;
  private final ProductQueryService queries;

  public ProductController(ProductService productService, ProductQueryService queries) {
    this.productService = productService;
    this.queries = queries;
  }

  @GetMapping("/")
  public String home() {
    return "redirect:/products";
  }

  @GetMapping("/products")
  public String list(
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "all") String filter,
      @RequestParam(defaultValue = "name") String sort,
      Model model) {
    var activeProducts = queries.listActive(null);
    var lowStockProducts = queries.lowStock();
    var searchResults = q == null || q.isBlank() ? activeProducts : queries.listActive(q);
    var outOfStockCount =
        activeProducts.stream().filter(product -> product.currentStock() == 0).count();
    var selectedFilter =
        switch (filter) {
          case "low-stock", "out-of-stock" -> filter;
          default -> "all";
        };
    var visibleProducts =
        switch (selectedFilter) {
          case "low-stock" ->
              searchResults.stream()
                  .filter(product -> product.currentStock() <= product.minimumStock())
                  .toList();
          case "out-of-stock" ->
              searchResults.stream().filter(product -> product.currentStock() == 0).toList();
          default -> searchResults;
        };
    var selectedSort =
        switch (sort) {
          case "stock-asc", "stock-desc", "sku" -> sort;
          default -> "name";
        };
    Comparator<Product> productOrder =
        switch (selectedSort) {
          case "stock-asc" ->
              Comparator.comparingInt(Product::currentStock)
                  .thenComparing(Product::name, String.CASE_INSENSITIVE_ORDER);
          case "stock-desc" ->
              Comparator.comparingInt(Product::currentStock)
                  .reversed()
                  .thenComparing(Product::name, String.CASE_INSENSITIVE_ORDER);
          case "sku" -> Comparator.comparing(Product::sku, String.CASE_INSENSITIVE_ORDER);
          default -> Comparator.comparing(Product::name, String.CASE_INSENSITIVE_ORDER);
        };
    visibleProducts = visibleProducts.stream().sorted(productOrder).toList();
    model.addAttribute("products", visibleProducts);
    model.addAttribute("activeProductCount", activeProducts.size());
    model.addAttribute(
        "totalStockUnits",
        activeProducts.stream().mapToLong(Product::currentStock).sum());
    model.addAttribute("lowStockCount", lowStockProducts.size());
    model.addAttribute("outOfStockCount", outOfStockCount);
    model.addAttribute("recentMovements", queries.recentMovements(5));
    model.addAttribute("query", q == null ? "" : q);
    model.addAttribute("selectedFilter", selectedFilter);
    model.addAttribute("selectedSort", selectedSort);
    return "products/list";
  }

  @GetMapping("/products/low-stock")
  public String lowStock(Model model) {
    model.addAttribute("products", queries.lowStock());
    return "products/low-stock";
  }

  @GetMapping("/products/archived")
  public String archived(Model model) {
    model.addAttribute("products", queries.archived());
    return "products/archived";
  }

  @GetMapping("/products/new")
  public String newProduct(Model model) {
    model.addAttribute("productForm", new ProductForm());
    model.addAttribute("pageTitle", "Produkt anlegen");
    model.addAttribute("formAction", "/products");
    return "products/form";
  }

  @PostMapping("/products")
  public String create(
      @Valid @ModelAttribute ProductForm productForm,
      BindingResult result,
      Model model,
      RedirectAttributes redirect) {
    if (result.hasErrors()) {
      model.addAttribute("pageTitle", "Produkt anlegen");
      model.addAttribute("formAction", "/products");
      return "products/form";
    }
    try {
      Product product =
          productService.createProduct(
              productForm.getSku(), productForm.getName(), productForm.getMinimumStock());
      redirect.addFlashAttribute("success", "Produkt wurde angelegt. Anfangsbestand: 0.");
      return "redirect:/products/" + product.id();
    } catch (StockFlowException exception) {
      result.rejectValue("sku", "duplicate", exception.getMessage());
      model.addAttribute("pageTitle", "Produkt anlegen");
      model.addAttribute("formAction", "/products");
      return "products/form";
    }
  }

  @GetMapping("/products/{id}")
  public String details(@PathVariable UUID id, Model model) {
    model.addAttribute("product", queries.product(id));
    model.addAttribute("movements", queries.history(id));
    model.addAttribute("movementForm", new MovementForm());
    model.addAttribute("stocktakeForm", new StocktakeForm());
    return "products/detail";
  }

  @GetMapping("/products/{id}/edit")
  public String edit(@PathVariable UUID id, Model model) {
    model.addAttribute("productForm", new ProductForm(queries.product(id)));
    model.addAttribute("productId", id);
    model.addAttribute("pageTitle", "Produkt bearbeiten");
    model.addAttribute("formAction", "/products/" + id + "/edit");
    return "products/form";
  }

  @PostMapping("/products/{id}/edit")
  public String update(
      @PathVariable UUID id,
      @Valid @ModelAttribute ProductForm productForm,
      BindingResult result,
      Model model,
      RedirectAttributes redirect) {
    if (result.hasErrors()) {
      model.addAttribute("productId", id);
      model.addAttribute("pageTitle", "Produkt bearbeiten");
      model.addAttribute("formAction", "/products/" + id + "/edit");
      return "products/form";
    }
    try {
      productService.updateProduct(
          id, productForm.getSku(), productForm.getName(), productForm.getMinimumStock());
      redirect.addFlashAttribute("success", "Produktdaten wurden gespeichert.");
      return "redirect:/products/" + id;
    } catch (StockFlowException exception) {
      result.rejectValue("sku", "duplicate", exception.getMessage());
      model.addAttribute("productId", id);
      model.addAttribute("pageTitle", "Produkt bearbeiten");
      model.addAttribute("formAction", "/products/" + id + "/edit");
      return "products/form";
    }
  }

  @PostMapping("/products/{id}/archive")
  public String archive(@PathVariable UUID id, RedirectAttributes redirect) {
    try {
      productService.archiveProduct(id);
      redirect.addFlashAttribute("success", "Produkt wurde archiviert.");
      return "redirect:/products";
    } catch (StockFlowException exception) {
      redirect.addFlashAttribute("error", exception.getMessage());
      return "redirect:/products/" + id;
    }
  }
}

