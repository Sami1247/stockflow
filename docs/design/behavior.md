# StockFlow – Verhaltensmodelle

## SD-01 – Zugang buchen (REQ-03, REQ-05)

```mermaid
sequenceDiagram
    actor User as Lagerverantwortliche Person
    participant UI as Präsentation
    participant Service as StockMovementService
    participant Tx as TransactionRunner
    participant PR as ProductRepository
    participant Product as Product
    participant MR as StockMovementRepository

    User->>UI: Zugang(productId, Menge, Notiz)
    UI->>Service: bookReceipt(productId, Menge, Notiz)
    Service->>Tx: execute(transaction)
    Tx->>PR: findById(productId)
    PR-->>Tx: Product
    Tx->>Product: increaseStock(Menge)
    Product-->>Tx: balanceAfter
    Tx->>MR: save(RECEIPT, Menge, balanceAfter)
    Tx->>PR: save(Product mit aktuellem Bestand)
    Tx-->>Service: commit + Bewegung
    Service-->>UI: Erfolg, neuer Bestand, Bewegung
    UI-->>User: Aktualisierten Bestand und Historie anzeigen
```

Ungültige Mengen oder archivierte Produkte werden vor dem Commit abgewiesen. Scheitert das Speichern einer der Änderungen, rollt der Transaktionsrahmen beide Änderungen zurück.

## SD-02 – Entnahme buchen (REQ-04, REQ-05, NFR-02)

```mermaid
sequenceDiagram
    actor User as Lagerverantwortliche Person
    participant UI as Präsentation
    participant Service as StockMovementService
    participant Tx as TransactionRunner
    participant PR as ProductRepository
    participant Product as Product
    participant MR as StockMovementRepository

    User->>UI: Entnahme(productId, Menge, Notiz)
    UI->>Service: bookIssue(productId, Menge, Notiz)
    Service->>Tx: execute(transaction)
    Tx->>PR: findById(productId)
    PR-->>Tx: Product(currentStock)
    Tx->>Product: decreaseStock(Menge)
    alt Menge gültig und nicht größer als Bestand
        Product-->>Tx: balanceAfter
        Tx->>MR: save(ISSUE, Menge, balanceAfter)
        Tx->>PR: save(Product mit aktuellem Bestand)
        Tx-->>Service: commit + Bewegung
        Service-->>UI: Erfolg, neuer Bestand, Bewegung
        UI-->>User: Aktualisierten Bestand und Historie anzeigen
    else Menge ungültig oder größer als Bestand
        Product-->>Tx: Fachlicher Fehler
        Tx-->>Service: rollback, Fehlergrund
        Service-->>UI: Ablehnung mit verfügbarem Bestand
        UI-->>User: Fehler anzeigen; Bestand und Historie unverändert
    end
```

## SD-03 – Inventur abgleichen (REQ-08, NFR-02)

```mermaid
sequenceDiagram
    actor User as Lagerverantwortliche Person
    participant UI as Präsentation
    participant Service as StockMovementService
    participant Tx as TransactionRunner
    participant PR as ProductRepository
    participant Product as Product
    participant MR as StockMovementRepository

    User->>UI: Inventur(productId, gezählter Bestand, Notiz)
    UI->>Service: reconcileCount(productId, gezählter Bestand, Notiz)
    Service->>Tx: execute(transaction)
    Tx->>PR: findById(productId)
    PR-->>Tx: aktives Product(currentStock)
    Service->>Product: countStock(gezählter Bestand)
    alt Bestand weicht ab
        Product-->>Service: Product mit gezähltem Bestand
        Service->>MR: save(COUNT_UP oder COUNT_DOWN, Differenz, balanceAfter)
        Service->>PR: save(Product mit neuem Bestand)
        Tx-->>Service: commit + Korrekturbewegung
        Service-->>UI: Korrektur gespeichert
    else Bestand stimmt überein
        Service-->>UI: keine Bewegung erforderlich
    end
```

## Ablaufskizze – Niedrigbestand anzeigen (REQ-06)

```mermaid
flowchart TD
    A[Anfrage Niedrigbestandsübersicht] --> B[Anwendungsschicht ruft ProductRepository.findLowStock auf]
    B --> C{Produkt aktiv und currentStock <= minimumStock?}
    C -->|Ja| D[Produkt in Ergebnis aufnehmen]
    C -->|Nein| E[Produkt aus Ergebnis ausschließen]
    D --> F[Ergebnis an Präsentation zurückgeben]
    E --> F
    F --> G[Übersicht anzeigen]
```


