package de.hsflensburg.stockflow.web;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class MovementForm {

  @NotNull(message = "Bitte gib eine Menge ein.")
  @Positive(message = "Die Menge muss größer als null sein.")
  private Integer quantity;

  @Size(max = 500, message = "Die Notiz darf höchstens 500 Zeichen enthalten.")
  private String note;

  public Integer getQuantity() {
    return quantity;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }
}
