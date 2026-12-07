package de.hsflensburg.stockflow.web;

import de.hsflensburg.stockflow.application.ProductQueryService;
import de.hsflensburg.stockflow.application.StockMovementService;
import de.hsflensburg.stockflow.domain.StockFlowException;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StockMovementController {

  private final StockMovementService movements;
  private final ProductQueryService queries;

  public StockMovementController(StockMovementService movements, ProductQueryService queries) {
    this.movements = movements;
    this.queries = queries;
  }

  @PostMapping("/products/{id}/receipts")
  public String receipt(
      @PathVariable UUID id,
      @Valid @ModelAttribute MovementForm form,
      BindingResult result,
      RedirectAttributes redirect) {
    if (result.hasErrors()) {
      redirect.addFlashAttribute(
          "error",
          result.getFieldError() == null
              ? "Bitte prüfe die Eingaben."
              : result.getFieldError().getDefaultMessage());
      return "redirect:/products/" + id;
    }
    try {
      movements.bookReceipt(id, form.getQuantity(), form.getNote());
      redirect.addFlashAttribute("success", "Zugang wurde gebucht.");
    } catch (StockFlowException exception) {
      redirect.addFlashAttribute("error", exception.getMessage());
    }
    return "redirect:/products/" + id;
  }

  @PostMapping("/products/{id}/issues")
  public String issue(
      @PathVariable UUID id,
      @Valid @ModelAttribute MovementForm form,
      BindingResult result,
      RedirectAttributes redirect) {
    if (result.hasErrors()) {
      redirect.addFlashAttribute(
          "error",
          result.getFieldError() == null
              ? "Bitte prüfe die Eingaben."
              : result.getFieldError().getDefaultMessage());
      return "redirect:/products/" + id;
    }
    try {
      movements.bookIssue(id, form.getQuantity(), form.getNote());
      redirect.addFlashAttribute("success", "Entnahme wurde gebucht.");
    } catch (StockFlowException exception) {
      redirect.addFlashAttribute("error", exception.getMessage());
    }
    return "redirect:/products/" + id;
  }

  @PostMapping("/products/{id}/stocktakes")
  public String stocktake(
      @PathVariable UUID id,
      @Valid @ModelAttribute StocktakeForm form,
      BindingResult result,
      RedirectAttributes redirect) {
    if (result.hasErrors()) {
      redirect.addFlashAttribute(
          "error",
          result.getFieldError() == null
              ? "Bitte prüfe den gezählten Bestand."
              : result.getFieldError().getDefaultMessage());
      return "redirect:/products/" + id + "#stocktake";
    }
    try {
      var movement = movements.reconcileCount(id, form.getCountedStock(), form.getNote());
      redirect.addFlashAttribute(
          "success",
          movement.isPresent()
              ? "Inventur abgeschlossen. Die Bestandskorrektur wurde gespeichert."
              : "Inventur abgeschlossen. Der gezählte Bestand stimmt bereits überein.");
    } catch (StockFlowException exception) {
      redirect.addFlashAttribute("error", exception.getMessage());
    }
    return "redirect:/products/" + id + "#stocktake";
  }
}

