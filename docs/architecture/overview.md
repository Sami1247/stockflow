# StockFlow – Architekturentwurf

> Entwurf 0.4. ADR-01 bis ADR-04 sind akzeptiert. Deployment über den lokalen MVP-Betrieb hinaus bleibt offen.

## Architekturziele

1. Die Bestandsregeln aus REQ-03 und REQ-04 sind zentral und automatisiert prüfbar.
2. Bestand und Bewegungshistorie bleiben gemäß NFR-02 konsistent.
3. Darstellung, Anwendungsabläufe, Fachregeln und Persistenz bleiben gemäß NFR-05 voneinander getrennt.
4. Das MVP bleibt als lokale Einzelplatzanwendung mit einem Lager und einer Nutzerrolle einfach ausführbar.

## Gewählter Stil: modularer Monolith mit Schichten

StockFlow wird als eine Anwendung mit klar getrennten Schichten entworfen. Die Module liegen in einem gemeinsamen Projekt und werden als eine Einheit gestartet und veröffentlicht. Fachregeln liegen im Domain-Modul; UI und Datenzugriff greifen nicht direkt auf interne Details der jeweils anderen Schichten zu.

### Schichten

| Schicht | Verantwortung | Beispiele |
|---|---|---|
| Präsentation | Eingaben entgegennehmen, Produkt- und Bewegungsdaten anzeigen, verständliche Fehler darstellen und CSV-Dateien ausliefern | Spring MVC mit Thymeleaf: sortierbare Produktliste, Produktdetail, Zugang-/Entnahme-/Inventurformular, Niedrigbestandsansicht, CSV-Download |
| Anwendung | Use Cases koordinieren, Abfragen und Exporte aufbereiten und Grenzen für Transaktionen festlegen | `CreateProduct`, `BookStockReceipt`, `BookStockIssue`, `ReconcileStockCount`, `GetLowStockProducts`, `CsvExportService` |
| Domäne | Fachbegriffe, Regeln und Zustände modellieren; Bestandsregeln durchsetzen | `Product`, `StockMovement`, SKU-Eindeutigkeit, nicht-negativer Bestand, Inventurkorrektur |
| Persistenzadapter | Produkte und Bewegungen laden und speichern | Spring Data JPA-Implementierungen der Repository-Schnittstellen |
| Persistenzspeicher | Daten nach Neustart erhalten | lokale, dateibasierte H2-Datenbank |

Die Abhängigkeiten zeigen nach innen: Präsentation ruft Anwendungsfälle auf; Anwendungsfälle koordinieren die Domäne und verwenden Repository-Schnittstellen; Persistenzadapter implementieren diese Schnittstellen. Die Domäne hängt nicht von UI oder Datenbankbibliotheken ab.

## Komponentendiagramm

```mermaid
flowchart LR
    Staff["Lagerverantwortliche Person"] -->|Bedienung| UI["Präsentationsmodul\nProdukt-, Bewegungs- und Niedrigbestandsansichten"]
    UI -->|Use-Case-Aufrufe / Eingaben| App["Anwendungsschicht\nProdukt- und Lagerbewegungsdienste"]
    App -->|Fachoperationen| Domain["Domänenmodul\nProdukt, Lagerbewegung, Bestandsregeln"]
    App -->|ProductRepository / StockMovementRepository| Ports["Repository-Schnittstellen"]
    Adapters["Persistenzadapter"] -.->|implementiert| Ports
    Adapters -->|Lese-/Schreiboperationen| DB[("Persistenzspeicher")]
```

Formale UML-Komponentendiagramm-Quelle mit explizit benötigten und bereitgestellten Schnittstellen:

```plantuml
@startuml
actor "Lagerverantwortliche Person" as Staff
component "Präsentationsmodul" as UI
component "Anwendungsschicht" as App
component "Domänenmodul" as Domain
interface "ProductRepository" as ProductRepository
interface "StockMovementRepository" as StockMovementRepository
interface "TransactionRunner" as TransactionRunner
component "Persistenzadapter" as Adapter
database "Relationaler Persistenzspeicher" as DB

Staff --> UI : Bedienung
UI --> App : Use-Case-Aufrufe
App --> Domain : Fachoperationen
App ..> ProductRepository : benötigt
App ..> StockMovementRepository : benötigt
App ..> TransactionRunner : benötigt
Adapter ..|> ProductRepository : stellt bereit
Adapter ..|> StockMovementRepository : stellt bereit
Adapter ..|> TransactionRunner : stellt bereit
Adapter --> DB : Lese-/Schreiboperationen
@enduml
```

### Schnittstellen

| Schnittstelle | Anbieter → Nutzer | Vertrag auf logischer Ebene |
|---|---|---|
| Produktverwaltung | Präsentation → Anwendung | Produkt anlegen, bearbeiten, archivieren, suchen; Eingaben werden validiert; Fehler werden fachlich verständlich zurückgegeben (REQ-01, REQ-02, REQ-07). |
| Lagerbewegungsdienst | Präsentation → Anwendung | Zugang, Entnahme oder Bestandsabgleich anfordern; Erfolg liefert aktualisierten Bestand und Bewegung (bei Abweichung); Ablehnung ändert Bestand und Historie nicht (REQ-03 bis REQ-05, REQ-08). |
| Bestandsabfragen | Präsentation → Anwendung | Produktliste, Produktverlauf, Niedrigbestandsprodukte und Exportdaten liefern (REQ-02, REQ-05, REQ-06, REQ-09). |
| `ProductRepository` | Anwendung → Persistenzadapter | Produkt nach ID/SKU laden, speichern und suchen; SKU bleibt eindeutig. |
| `StockMovementRepository` | Anwendung → Persistenzadapter | Bewegungen speichern und chronologisch pro Produkt, begrenzt auf aktuelle Einträge oder vollständig für CSV lesen. |
| Transaktionsgrenze | Anwendung → Persistenzadapter | Eine Bewegung und die aktuelle Produktmenge werden atomar gespeichert; Bestand und Historie dürfen bei Fehler nicht teilweise geändert werden (NFR-02). |

Die Tabelle beschreibt fachliche Verträge, keine bereits festgelegten Programmiersprachen- oder HTTP-Signaturen.

## Technologiezuordnung

ADR-04 legt Java 21, Spring Boot 4.1.x, Spring MVC mit Thymeleaf, Spring Data JPA mit einer dateibasierten H2-Datenbank und JUnit 5 fest. Die UI bleibt in derselben Webanwendung; es wird kein zusätzliches JavaScript-Frontend und kein separater API-Server eingeführt. Die Anwendungsschichten bleiben unabhängig von Thymeleaf und JPA.

## Daten- und Kontrollfluss: Inventur abgleichen

1. Die Präsentation sendet Produkt-ID und gezählten Bestand an den Use Case `ReconcileStockCount`.
2. Die Anwendung lädt das Produkt samt aktuellem Bestand über die Repository-Schnittstelle.
3. Die Anwendung stellt sicher, dass das Produkt aktiv ist; die Domäne weist einen negativen gezählten Bestand ab.
4. Bei einer Abweichung erzeugt die Domäne eine Inventurkorrektur und aktualisiert die aktuelle Produktmenge; die Anwendung speichert beides innerhalb einer Transaktion. Ohne Abweichung wird keine Bewegung geschrieben.
5. Die Anwendung gibt den aktualisierten Bestand und, falls eine Korrektur nötig war, die neue Bewegung an die Präsentation zurück.
6. Bei ungültiger Eingabe oder Speicherfehler wird kein erfolgreicher Zustand bestätigt; die Präsentation zeigt eine konkrete Meldung.

## Qualitätsanforderungen und architektonische Unterstützung

| Qualitätsanforderung | Architekturmechanismus | Trade-off / Grenze |
|---|---|---|
| NFR-01 Antwortzeit | Produkt- und Niedrigbestandsabfragen sind gezielte Datenbankabfragen mit passenden Indizes; der definierte 5.000-/20.000-Datensatz wurde innerhalb des Antwortzeitziels gemessen. | Der Messwert gilt für die dokumentierte lokale Testumgebung; andere Hardware und Mehrbenutzerbetrieb sind nicht abgedeckt. |
| NFR-02 Bestandsintegrität | Eine zentrale Domänenregel plus atomare Speicherung verhindern negative oder teilweise gebuchte Bestände. | Datenbanktransaktionen und Fehlerbehandlung müssen korrekt umgesetzt werden. |
| NFR-03 Datenpersistenz | Persistenz ist hinter Repository-Schnittstellen gekapselt und wird nicht durch flüchtigen UI-Zustand ersetzt. | Backup und Mehrbenutzerbetrieb sind nicht Teil des MVP. |
| NFR-04 verständliche Fehler | Domänen-/Anwendungsfehler werden an der Präsentationsgrenze in feldbezogene Rückmeldungen der Thymeleaf-Formulare umgesetzt. | Manuelle Abnahme der Fehlerhinweise steht noch aus. |
| NFR-05 Änderbarkeit und Testbarkeit | Module und Repository-Schnittstellen trennen Fachlogik von Darstellung und Speichertechnik. | Bei einer sehr kleinen App entsteht etwas Strukturaufwand; zusätzliche Schichten ohne konkreten Zweck werden vermieden. |

## Betrachtete Alternativen

- **Einfacher Monolith ohne Schichtengrenzen:** Weniger Startaufwand, aber Bestandsregeln könnten sich in UI und Datenzugriff verteilen. Das erschwert Tests und spätere Änderungen.
- **Microservices:** Unabhängige Bereitstellung und Skalierung wären möglich, bringen für einen einzelnen Entwickler und ein kleines Lager aber Netzwerk-, Deployment- und Datenkonsistenzaufwand ohne MVP-Nutzen.
- **Streng geschichteter modularer Monolith (gewählt):** Eine ausführbare Einheit mit expliziten Grenzen bietet für den MVP den passenden Kompromiss aus Einfachheit, Testbarkeit und Erweiterbarkeit.

## Offene Architekturentscheidungen

- Falls Hosting oder Mehrbenutzerbetrieb später in den Umfang kommt, PostgreSQL und passende Deployment-Optionen neu bewerten.

