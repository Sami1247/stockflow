package de.hsflensburg.stockflow.persistence;

import de.hsflensburg.stockflow.application.TransactionRunner;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component
class SpringTransactionRunner implements TransactionRunner {

  private final TransactionTemplate transactions;

  SpringTransactionRunner(PlatformTransactionManager transactionManager) {
    transactions = new TransactionTemplate(transactionManager);
  }

  @Override
  public <T> T execute(Supplier<T> work) {
    return transactions.execute(status -> work.get());
  }
}
