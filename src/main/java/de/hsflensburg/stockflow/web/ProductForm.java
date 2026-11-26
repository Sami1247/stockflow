package de.hsflensburg.stockflow.web;

import de.hsflensburg.stockflow.domain.Product;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProductForm {

  @NotBlank(message = "Bitte gib eine Artikelnummer ein.")
  @Size(max = 80, message = "Die Artikelnummer darf höchstens 80 Zeichen enthalten.")
  private String sku;

  @NotBlank(message = "Bitte gib einen Produktnamen ein.")
  @Size(max = 160, message = "Der Name darf höchstens 160 Zeichen enthalten.")
  private String name;

  @NotNull(message = "Bitte gib einen Mindestbestand ein.")
  @Min(value = 0, message = "Der Mindestbestand darf nicht negativ sein.")
  private Integer minimumStock;

  public ProductForm() {}

  public ProductForm(Product product) {
    sku = product.sku();
    name = product.name();
    minimumStock = product.minimumStock();
  }

  public String getSku() {
    return sku;
  }

  public void setSku(String sku) {
    this.sku = sku;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Integer getMinimumStock() {
    return minimumStock;
  }

  public void setMinimumStock(Integer minimumStock) {
    this.minimumStock = minimumStock;
  }
}
