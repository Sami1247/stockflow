package de.hsflensburg.stockflow.application;

import de.hsflensburg.stockflow.domain.Product;
import de.hsflensburg.stockflow.domain.StockMovement;

public record RecentStockMovement(StockMovement movement, Product product) {}
