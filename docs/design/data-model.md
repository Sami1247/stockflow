# StockFlow – Datenmodell

> Relationales JPA-Datenmodell für die dateibasierte H2-Datenbank gemäß ADR-04. Die Datenbank erzwingt Primärschlüssel, SKU-Eindeutigkeit, Pflichtfelder und den Fremdschlüssel zur Bewegung. Bestandsinvarianten werden in der Domäne geprüft; für sie sind derzeit keine SQL-`CHECK`-Constraints definiert.

```mermaid
erDiagram
    PRODUCT ||--o{ STOCK_MOVEMENT : has

    PRODUCT {
        uuid id PK
        string sku UK
        string name
        int minimum_stock
        int current_stock
        boolean active
        datetime created_at
        datetime updated_at
    }

    STOCK_MOVEMENT {
        uuid id PK
        uuid product_id FK
        string type
        int quantity
        datetime occurred_at
        string note
        int balance_after
    }
```

## Beziehungen und Einschränkungen

- Ein `Product` hat null oder mehrere `StockMovement`-Datensätze.
- Jede `StockMovement` gehört genau zu einem `Product`.
- `PRODUCT.sku` besitzt eine eindeutige Einschränkung. Die Eindeutigkeit gilt auch bei `active = false`.
- **Anwendungsinvarianten:** `minimum_stock` und `current_stock` sind nicht negativ; `quantity` ist größer als null; `balance_after` ist nicht negativ; `type` ist einer der Werte `RECEIPT`, `ISSUE`, `COUNT_UP` oder `COUNT_DOWN`. `Product` und `StockMovement` prüfen diese Regeln vor dem Speichern; die Datenbank erzwingt sie nicht mit `CHECK`-Constraints.
- `current_stock` wird bei der Anlage eines Produkts auf null gesetzt. `note` in `STOCK_MOVEMENT` darf leer sein; `occurred_at` und `balance_after` werden bei erfolgreicher Buchung gespeichert.
- Produkte werden archiviert und nicht physisch gelöscht, damit die Bewegungshistorie erhalten bleibt.
- Das Löschen eines Produkts mit Bewegungen wird durch Fremdschlüsselregeln verhindert.
- Zugang, Entnahme und Inventurkorrektur, Aktualisierung von `current_stock` und Speicherung von `balance_after` erfolgen innerhalb einer Datenbanktransaktion. Eine Zählung ohne Abweichung erzeugt keine Bewegung.

## Indizes für den MVP

- Eindeutiger Index auf `PRODUCT.sku`.
- Index auf `PRODUCT(active, name)` zur Sortierung der aktiven Produktliste.
- Index auf `PRODUCT(active, current_stock, minimum_stock)` für die Niedrigbestandsabfrage.
- Zusammengesetzter Index auf `STOCK_MOVEMENT(product_id, occurred_at, id)` zur Anzeige der Produkthistorie mit stabiler Reihenfolge.
- Die Teiltextsuche nach SKU und Name verwendet eine `lower(... like ...)`-Abfrage; ihr Verhalten wurde mit dem 5.000-Produkte-Datensatz im Performancecheck geprüft.

## Bestandsprojektion

`PRODUCT.current_stock` ist die gespeicherte aktuelle Menge und wird ausschließlich durch erfolgreiche Lagerbewegungen aktualisiert. `STOCK_MOVEMENT` hält die dauerhafte Änderungsspur einschließlich `balance_after`. Inventurkorrekturen erfassen die positive Differenz als `COUNT_UP` oder `COUNT_DOWN`; dadurch bleibt die Bewegungsmenge positiv. Beide Tabellen werden atomar aktualisiert. Direkte manuelle Änderungen an `current_stock` sind kein erlaubter Anwendungsfall.


