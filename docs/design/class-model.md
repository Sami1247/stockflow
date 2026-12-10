# StockFlow – UML-Klassendiagramm

> Entwurf 0.3, Abgleich vom 10.12.2026. Das Modell zeigt die fachlichen Klassen und tatsächlich implementierten Anwendungs- und Repository-Verträge; Framework- und Datenbanktypen bleiben ausgeblendet.

```mermaid
classDiagram
    class Product {
        +UUID id
        +String sku
        +String name
        +int minimumStock
        +int currentStock
        +bool active
        +Instant createdAt
        +Instant updatedAt
        +updateDetails(sku, name, minimumStock, now) Product
        +receive(quantity, now) Product
        +issue(quantity, now) Product
        +countStock(countedStock, now) Product
        +archive(now) Product
    }

    class StockMovement {
        +UUID id
        +UUID productId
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
        +createProduct(sku, name, minimumStock) Product
        +updateProduct(id, sku, name, minimumStock) Product
        +archiveProduct(id) Product
    }

    class ProductQueryService {
        +listActive(query) Product[*]
        +lowStock() Product[*]
        +archived() Product[*]
        +product(id) Product
        +history(id) StockMovement[*]
        +recentMovements(limit) RecentStockMovement[*]
        +allForExport() Product[*]
        +allMovementsForExport() StockMovement[*]
    }

    class RecentStockMovement {
        +StockMovement movement
        +Product product
    }

    class StockMovementService {
        +bookReceipt(productId, quantity, note) StockMovement
        +bookIssue(productId, quantity, note) StockMovement
        +reconcileCount(productId, countedStock, note) Optional~StockMovement~
    }

    class CsvExportService {
        +products() byte[]
        +movements() byte[]
    }

    class ProductRepository {
        <<interface>>
        +findById(id) Optional~Product~
        +existsBySku(sku) bool
        +findBySkuOwner(sku) Optional~UUID~
        +findActive() Product[*]
        +findArchived() Product[*]
        +searchActive(query) Product[*]
        +findLowStock() Product[*]
        +save(product) Product
    }

    class StockMovementRepository {
        <<interface>>
        +save(movement) StockMovement
        +findByProduct(productId) StockMovement[*]
        +findRecent(limit) StockMovement[*]
        +findAll() StockMovement[*]
    }

    class TransactionRunner {
        <<interface>>
        +execute(Supplier~T~ work) T
    }

    Product "1" <-- "0..*" StockMovement : records
    StockMovement --> MovementType
    ProductService --> ProductRepository : uses
    ProductQueryService --> ProductRepository : reads
    ProductQueryService --> StockMovementRepository : reads
    ProductQueryService --> RecentStockMovement : creates
    RecentStockMovement --> Product
    RecentStockMovement --> StockMovement
    StockMovementService --> ProductRepository : uses
    StockMovementService --> StockMovementRepository : uses
    StockMovementService --> TransactionRunner : uses
    CsvExportService --> ProductQueryService : reads
```

## Verantwortlichkeiten und Regeln

- `Product` ist ein unveränderlicher Datensatz und schützt seine Zustandsregeln: SKU und Name sind erforderlich, Mindestbestand und aktueller Bestand sind nicht negativ. `receive`, `issue`, `countStock` und `archive` liefern jeweils ein neues `Product`; `issue` weist Entnahmen über dem Bestand ab.
- `Product.create` und `StockMovement.create` sind statische Fabrikmethoden; das Diagramm konzentriert sich auf die Zustands- und Anwendungsoperationen.
- Ein neu angelegtes `Product` erhält `currentStock = 0`. Ein Anfangsbestand wird als `StockMovement` vom Typ `RECEIPT` erfasst (AC-REQ-01-04, AC-US01-04).
- `StockMovement` ist ein unveränderlicher Datensatz einer erfolgreichen Änderung. Änderungsmengen sind positiv; `balanceAfter` dokumentiert das Ergebnis genau dieser Bewegung.
- `StockMovement.note` ist optional; `occurredAt` wird vom System bei der erfolgreichen Buchung gesetzt.
- `ProductService` verwaltet Anlage, Stammdatenänderung und Archivierung. `StockMovementService` koordiniert Zugänge, Entnahmen und Inventurkorrekturen samt atomarem Speichern von Produkt und Bewegung.
- `ProductQueryService` bündelt Produkt-, Verlaufs- und Exportabfragen; für die Startseitenliste verknüpft `recentMovements` eine Bewegung mit ihrem Produkt in `RecentStockMovement`.
- `CsvExportService` erstellt die zwei CSV-Dateien aus den Abfragen von `ProductQueryService`; `CsvExportController` liefert sie als Downloads aus.
- `StockMovementRepository.findByProduct`, `findRecent` und `findAll` liefern Bewegungen nach Zeitpunkt und ID absteigend sortiert; `findRecent` begrenzt zusätzlich die Anzahl.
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


