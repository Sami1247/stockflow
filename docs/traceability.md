# StockFlow – Traceability-Matrix

> Die Kernanwendung ist implementiert. Die Pfade zeigen die aktuellen Dateien; noch offene Qualitätsprüfungen und Commit-Verweise werden ergänzt.
> Verkürzte Code-Pfade sind relativ zu `src/main/java/de/hsflensburg/stockflow/` angegeben.

| Requirement | Entwurf / Architektur | Code-Elemente | Tests und Status |
|---|---|---|---|
| REQ-01 | Produktmodell, Produktverwaltung | `src/main/java/de/hsflensburg/stockflow/domain/Product.java`; `application/ProductService.java`; `persistence/ProductRepositoryAdapter.java` | TC-01, TC-02, TC-03; AT-01, AT-02 und AT-10 manuell bestanden (Nutzerin, 11.12.2026) |
| REQ-02 | Produktabfrage, Lagerkennzahlen, Produktfilter und Sortierung, Präsentationsschicht | `application/ProductQueryService.java`; `web/ProductController.java`; `templates/products/list.html` | TC-16; AT-06, AT-07 und AT-12 manuell bestanden (Nutzerin, 11.12.2026); AT-12 UI-Systemdurchlauf ebenfalls bestanden (08.12.2026) |
| REQ-03 | UC-01, `StockMovementService`, Transaktionsgrenze | `application/StockMovementService.java`; `domain/StockMovement.java`; `persistence/StockMovementRepositoryAdapter.java` | TC-04, TC-05, TC-12; AT-03 und AT-11 manuell bestanden (Nutzerin, 11.12.2026) |
| REQ-04 | UC-02, `Product.issue`, ADR-02 | `domain/Product.java`; `application/StockMovementService.java` | TC-06, TC-07, TC-12; AT-04 und AT-05 manuell bestanden (Nutzerin, 11.12.2026) |
| REQ-05 | UC-01/02/04, Bewegungsverlauf, Datenmodell | `domain/StockMovement.java`; `application/ProductQueryService.java`; `application/RecentStockMovement.java`; `persistence/SpringDataStockMovementRepository.java`; `persistence/StockMovementRepositoryAdapter.java`; `web/ProductController.java`; `templates/products/list.html`; `templates/products/detail.html` | TC-04, TC-06, TC-14, TC-15, TC-17; AT-03, AT-04, AT-08, AT-09, AT-10, AT-13 und AT-15 manuell bestanden (Nutzerin, 11.12.2026) |
| REQ-06 | UC-03, `ProductRepository.findLowStock` | `application/ProductQueryService.java`; `persistence/ProductRepositoryAdapter.java`; `templates/products/low-stock.html` | TC-08; AT-06 manuell bestanden (Nutzerin, 11.12.2026) |
| REQ-07 (Could) | Produktarchivierung, ADR-03 | `application/ProductService.java`; `domain/Product.java` | TC-10; AT-09 optional, manuell bestanden (Nutzerin, 11.12.2026) |
| REQ-08 (Should) | UC-04, ADR-02, transaktionale Inventurkorrektur | `web/StockMovementController.java`; `web/StocktakeForm.java`; `application/StockMovementService.java`; `domain/Product.java`; `domain/MovementType.java`; `domain/StockMovement.java`; `templates/products/detail.html` | TC-17 bis TC-20; AT-13 UI-Systemdurchlauf bestanden (08.12.2026) und manuell bestanden (Nutzerin, 11.12.2026) |
| REQ-09 (Should) | UC-05, US-08, read-only CSV-Export | `application/CsvExportService.java`; `application/ProductQueryService.java`; `application/StockMovementRepository.java`; `persistence/StockMovementRepositoryAdapter.java`; `web/CsvExportController.java`; `templates/products/list.html` | TC-21, TC-22 bestanden (GitHub Actions, 10.12.2026); AT-14 und AT-15 manuell bestanden (Nutzerin, 11.12.2026) |
| NFR-01 | Gezielte Produkt- und Niedrigbestandsabfragen, ADR-04 | `persistence/ProductRepositoryAdapter.java`; `docs/testing/test-report.md` | TC-13 bestanden (26.11.2026; 5.000 Produkte / 20.000 Bewegungen) |
| NFR-02 | Fachinvarianten, Transaktionsgrenze, ADR-02 | `domain/Product.java`; `application/StockMovementService.java`; `persistence/SpringTransactionRunner.java` | TC-04, TC-06, TC-07, TC-12; AT-05 |
| NFR-03 | Datenmodell, dateibasierte H2-Persistenz, ADR-04 | `src/main/resources/application.properties`; `persistence/ProductEntity.java`; `persistence/StockMovementEntity.java` | TC-11 und Systemcheck AT-08 bestanden (26.11.2026); AT-08 manuell bestanden (Nutzerin, 11.12.2026) |
| NFR-04 | Validierung und Rückmeldungen an der Präsentationsgrenze | `web/ProductController.java`; `web/StockMovementController.java`; `web/ProductForm.java`; `web/MovementForm.java`; `web/StocktakeForm.java`; Formular-Templates; `src/test/java/de/hsflensburg/stockflow/StockFlowWebTest.java` | TC-01, TC-19 und Web-Validierungstests bestanden; AT-01 bis AT-15 manuell bestanden (Nutzerin, 11.12.2026) |
| NFR-05 | Modularer Monolith, Repository-Schnittstellen, ADR-01 | Packages `domain`, `application`, `persistence`, `web` | TC-01 bis TC-12, TC-14, TC-15; Strukturreview |

## Regeln für die Pflege

- Anforderungen und Entscheidungen werden bei tatsächlichen Änderungen mit neuen IDs und nachvollziehbaren Verweisen ergänzt.
- REQ-/NFR-IDs und Test-IDs werden nicht wiederverwendet.
- Eine Änderung an einer Requirement-ID aktualisiert betroffene Use Cases, User Stories, Architektur-/Designverweise und Tests.
- Codepfade werden mit tatsächlichen Dateien abgeglichen. Tests erhalten einen Status, ein Ausführungsdatum und bei Fehlern einen GitHub-Issue-Verweis.
- Die Tabelle wird vor jedem Release geprüft; offene oder nicht abgedeckte Anforderungen werden sichtbar dokumentiert.

