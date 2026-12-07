package de.hsflensburg.stockflow.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StocktakeForm {

  @NotNull(message = "Bitte gib den gezählten Bestand ein.")
  @Min(value = 0, message = "Der gezählte Bestand darf nicht negativ sein.")
  private Integer countedStock;

  @Size(max = 500, message = "Die Notiz darf höchstens 500 Zeichen enthalten.")
  private String note;

  public Integer getCountedStock() {
    return countedStock;
  }

  public void setCountedStock(Integer countedStock) {
    this.countedStock = countedStock;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }
}
