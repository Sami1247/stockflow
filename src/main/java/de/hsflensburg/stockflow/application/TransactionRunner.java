package de.hsflensburg.stockflow.application;

import java.util.function.Supplier;

public interface TransactionRunner {
  <T> T execute(Supplier<T> work);
}
