# StockFlow – UML-Klassendiagramm

> Entwurf 0.1. Das Modell zeigt fachlich relevante Klassen und Schnittstellen, noch keine Framework- oder Datenbanktypen.

```mermaid
classDiagram
    class Product {
        +ProductId id
        +String sku
        +String name
        +int minimumStock
        +int currentStock
        +bool active
        +increaseStock(quantity) int
        +decreaseStock(quantity) int
        +countStock(countedStock) Product
        +archive() void
    }

    class StockMovement {
        +MovementId id
        +ProductId productId
        +MovementType type
        +int quantity
        +Instant occurredAt
        +String note
        +int balanceAfter
    }

    class MovementType {
        <<enumeration>>
        RECEIPT
        ISSUE
        COUNT_UP
        COUNT_DOWN
    }

    class ProductService {
        +createProduct(data) Product
        +updateProduct(id, data) Product
        +searchProducts(query) Product[*]
        +archiveProduct(id) void
    }

    class StockMovementService {
        +bookReceipt(productId, quantity, note) StockMovement
        +bookIssue(productId, quantity, note) StockMovement
        +reconcileCount(productId, countedStock, note) Optional~StockMovement~
        +getHistory(productId) StockMovement[*]
        +getLowStockProducts() Product[*]
    }

    class ProductRepository {
        <<interface>>
        +findById(id) Product
        +findBySku(sku) Product
        +search(query) Product[*]
        +findLowStock() Product[*]
        +save(product) void
    }

    class StockMovementRepository {
        <<interface>>
        +save(movement) void
        +findByProduct(productId) StockMovement[*]
    }

    class TransactionRunner {
        <<interface>>
        +execute(work) Result
    }

    Product "1" <-- "0..*" StockMovement : records
    StockMovement --> MovementType
    ProductService --> ProductRepository : uses
    StockMovementService --> ProductRepository : uses
    StockMovementService --> StockMovementRepository : uses
    StockMovementService --> TransactionRunner : uses
```

## Verantwortlichkeiten und Regeln

- `Product` schützt seine eigenen Zustandsregeln: SKU und Name sind erforderlich, Mindestbestand und aktueller Bestand sind nicht negativ; `decreaseStock` weist Entnahmen über dem Bestand ab.
- Ein neu angelegtes `Product` erhält `currentStock = 0`. Ein Anfangsbestand wird als `StockMovement` vom Typ `RECEIPT` erfasst (AC-REQ-01-04, AC-US01-04).
- `StockMovement` ist ein unveränderlicher Datensatz einer erfolgreichen Änderung. Änderungsmengen sind positiv; `balanceAfter` dokumentiert das Ergebnis genau dieser Bewegung.
- `StockMovement.note` ist optional; `occurredAt` wird vom System bei der erfolgreichen Buchung gesetzt.
- `StockMovementService` koordiniert das Laden des Produkts, die fachliche Änderung und das atomare Speichern von Produkt und Bewegung.
- Repository-Schnittstellen kapseln Persistenz. Die Domänenklassen kennen keine konkrete Datenbank.
- `TransactionRunner` sorgt dafür, dass Produktmenge und Bewegung gemeinsam festgeschrieben oder gemeinsam zurückgerollt werden.
- Es gibt im MVP keine `Warehouse`-Klasse, weil nur ein Lagerort verwaltet wird.

## Fachliche Invarianten

1. `sku` ist eindeutig, auch wenn ein Produkt archiviert ist.
2. `minimumStock >= 0` und `currentStock >= 0`.
3. Jede gespeicherte Bewegung hat `quantity > 0`.
4. Bei einer erfolgreichen Bewegung gilt `balanceAfter = vorheriger Bestand + quantity` für Zugang und `COUNT_UP`, `balanceAfter = vorheriger Bestand - quantity` für Entnahme und `COUNT_DOWN`.
5. Bei einer Inventurkorrektur entspricht `balanceAfter` dem nicht-negativen gezählten Bestand; ohne Abweichung wird keine Bewegung erzeugt.
6. Bei einer abgewiesenen Bewegung werden weder Produktmenge noch Historie geändert.


