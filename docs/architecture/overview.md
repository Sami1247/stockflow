# StockFlow – Architekturentwurf

> Entwurf 0.7, Abgleich vom 11.12.2026. ADR-01 bis ADR-04 sind akzeptiert. Deployment über den lokalen MVP-Betrieb hinaus bleibt offen.

## Architekturziele

1. Die Bestandsregeln aus REQ-03 und REQ-04 sind zentral und automatisiert prüfbar.
2. Bestand und Bewegungshistorie bleiben gemäß NFR-02 konsistent.
3. Darstellung, Anwendungsabläufe, Fachregeln und Persistenz bleiben gemäß NFR-05 voneinander getrennt.
4. Das MVP bleibt als lokale Einzelplatzanwendung mit einem Lager und einer Nutzerrolle einfach ausführbar.

## Gewählter Stil: modularer Monolith mit Schichten

StockFlow wird als eine Anwendung mit klar getrennten Schichten entworfen. Die logischen Bereiche sind Java-Pakete innerhalb eines Maven-Projekts; es gibt keine getrennten Maven- oder JPMS-Module. Die Anwendung wird als eine Einheit gestartet und veröffentlicht. Fachregeln liegen im Paket `domain`; UI und Datenzugriff greifen nicht direkt auf interne Details der jeweils anderen Schichten zu.

### Schichten und unterstützende Pakete

| Architekturbereich | Verantwortung | Beispiele |
|---|---|---|
| Präsentation (`web`) | Eingaben entgegennehmen, Produkt- und Bewegungsdaten anzeigen, verständliche Fehler darstellen und CSV-Dateien ausliefern | `ProductController`, `StockMovementController`, `CsvExportController`, `HelpController`; Thymeleaf-Ansichten |
| Anwendung (`application`) | Produkt- und Lagerbewegungsabläufe koordinieren, Abfragen und Exporte aufbereiten sowie Transaktionen anfordern | `ProductService`, `ProductQueryService`, `StockMovementService`, `CsvExportService` |
| Domäne (`domain`) | Fachbegriffe, unveränderliche Zustände und Bestandsregeln modellieren | `Product`, `StockMovement`, `MovementType`, `StockFlowException` |
| Unterstützendes Paket (`config`, keine Anwendungsschicht) | Zeitquelle bereitstellen und optional die lokale Demo initialisieren | `TimeConfiguration`, `DemoDataInitializer` |
| Persistenzadapter | Produkte und Bewegungen laden und speichern | Spring Data JPA-Implementierungen der Repository-Schnittstellen |
| Persistenzspeicher | Daten nach Neustart erhalten | lokale, dateibasierte H2-Datenbank |

Die Abhängigkeiten zeigen nach innen: Das Paket `web` ruft Anwendungsdienste auf; diese koordinieren die Domänenobjekte und verwenden Repository- sowie Transaktionsschnittstellen; `persistence` implementiert diese Schnittstellen. `domain` hängt nicht von UI- oder Datenbankbibliotheken ab.

## Komponentendiagramm

```mermaid
flowchart LR
    Staff["Lagerverantwortliche Person"] -->|Bedienung| UI["web-Paket\nProdukte, Bewegungen, Archiv, Hilfe, CSV"]
    UI -->|Aufrufe| App["application-Paket\nProductService, ProductQueryService, StockMovementService, CsvExportService"]
    App -->|Fachoperationen| Domain["domain-Paket\nProduct, StockMovement, MovementType"]
    App -->|ProductRepository / StockMovementRepository| Ports["Repository-Schnittstellen"]
    App -->|TransactionRunner| Tx["Transaktionsschnittstelle"]
    Adapters["Persistenzadapter"] -.->|implementiert| Ports
    Adapters -.->|implementiert| Tx
    Adapters -->|Lese-/Schreiboperationen| DB[("Persistenzspeicher")]
```

`config` ist kein eigenes fachliches Laufzeitmodul: `TimeConfiguration` stellt die `Clock` bereit. `DemoDataInitializer` läuft nur im Profil `demo` und erzeugt das Beispielszenario über Anwendungsdienste; die gesamte Initialisierung ist eine Transaktion.

Formale UML-Komponentendiagramm-Quelle mit explizit benötigten und bereitgestellten Schnittstellen:

```plantuml
@startuml
actor "Lagerverantwortliche Person" as Staff
component "web-Paket (Präsentation)" as UI
component "application-Paket" as App
component "domain-Paket" as Domain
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
| Produktverwaltung (`ProductService`) | Präsentation → Anwendung | `createProduct`, `updateProduct`, `archiveProduct`; Stammdatenvalidierung und SKU-Eindeutigkeit (REQ-01, REQ-07). |
| Lagerbewegungsdienst (`StockMovementService`) | Präsentation → Anwendung | `bookReceipt`, `bookIssue`, `reconcileCount`; Erfolg liefert die gespeicherte Bewegung, bei Inventur ohne Abweichung ein leeres `Optional`; Ablehnung verändert Bestand und Historie nicht (REQ-03 bis REQ-05, REQ-08). |
| Bestandsabfragen (`ProductQueryService`) | Präsentation → Anwendung | `listActive`, `lowStock`, `archived`, `product`, `history`, `recentMovements`; liefert Produkt- und Verlaufsdaten (REQ-02, REQ-05, REQ-06). |
| Produktübersicht (`ProductController.list`) | Anwendung → Präsentation | Ruft aktive Produkte, Niedrigbestandsdaten und fünf aktuelle Bewegungen ab; wendet Filter und Sortierung nach Name, Bestand oder Artikelnummer an (REQ-02, REQ-05, REQ-06). |
| CSV-Export (`CsvExportController` / `CsvExportService`) | Präsentation → Anwendung | `products` und `movements` liefern vollständige CSV-Downloads, ohne gespeicherte Daten zu verändern (REQ-09). |
| `ProductRepository` | Anwendung → Persistenzadapter | `findById`, `findBySkuOwner`, `existsBySku`, aktive/archivierte Produkte, Suche, Niedrigbestand und `save`; SKU bleibt auch bei archivierten Produkten eindeutig. |
| `StockMovementRepository` | Anwendung → Persistenzadapter | `save`, `findByProduct` (Zeitpunkt und ID absteigend), `findRecent(limit)` und `findAll` (vollständig, neueste zuerst). |
| Transaktionsgrenze | Anwendung → Persistenzadapter | Eine Bewegung und die aktuelle Produktmenge werden atomar gespeichert; Bestand und Historie dürfen bei Fehler nicht teilweise geändert werden (NFR-02). |

Die Tabelle nennt implementierte Repository-Verträge und ordnet sie fachlich ein. Die HTTP-Routen und MVC-Methoden gehören zur Präsentationsschicht und sind keine öffentlichen REST-API-Verträge.

## Technologiezuordnung

ADR-04 legt Java 21, Spring Boot 4.1.x, Spring MVC mit Thymeleaf, Spring Data JPA mit einer dateibasierten H2-Datenbank und JUnit 5 fest. Die UI bleibt in derselben Webanwendung; es wird kein zusätzliches JavaScript-Frontend und kein separater API-Server eingeführt. Da das MVP kein Login hat und lokal als Einzelplatzanwendung läuft, bindet der HTTP-Server in beiden Profilen ausschließlich an `127.0.0.1`. Die Anwendungsschichten bleiben unabhängig von Thymeleaf und JPA. Das optionale Profil `demo` verwendet die getrennte H2-Datei `data/stockflow-demo`; `DemoDataInitializer` legt darin über Produkt- und Bewegungsdienste einmalig und atomar das fiktive FjordRad-Sortiment an, falls die Datenbank noch leer ist. Die reguläre Datenbank bleibt davon getrennt.

## Laufzeit- und Bereitstellungssicht

StockFlow wird für das MVP als ein lokaler Prozess gestartet. Die Lagerperson öffnet die Oberfläche in einem Browser auf demselben Rechner. Der eingebettete Webserver nimmt Verbindungen ausschließlich über `127.0.0.1` an; ein separater Web- oder Datenbankserver ist nicht erforderlich. Spring Boot verwendet standardmäßig Port `8080`; das Demo-Profil verwendet Port `8082`. Beide Profile speichern ihre Daten getrennt in einer dateibasierten H2-Datenbank im Arbeitsverzeichnis.

```mermaid
flowchart LR
    Browser["Browser auf demselben Rechner\nhttp://127.0.0.1:8080 (Standard)\nhttp://127.0.0.1:8082 (Demo)"]
    App["Spring-Boot-Anwendung\nSpring MVC / Thymeleaf\ngebundener Host: 127.0.0.1"]
    H2[("Lokale H2-Datei\n./data/stockflow\noder ./data/stockflow-demo")]
    Browser -->|HTTP lokal| App
    App -->|JPA / JDBC| H2
```

### Betriebsgrenzen des MVP

- **Backup und Wiederherstellung:** Es gibt keinen automatisierten Sicherungsplan oder Wiederherstellungsablauf. Die lokale Datenbankdatei muss für den MVP manuell gesichert werden.
- **Datenbankmigrationen:** Es ist kein versioniertes Migrationstool wie Flyway oder Liquibase eingerichtet. Hibernate verwaltet das Schema derzeit mit `spring.jpa.hibernate.ddl-auto=update`; kontrollierte, nachvollziehbare Migrationen sind damit nicht Teil des MVP.
- **Gleichzeitige Buchungen:** Die Anwendung ist für eine einzelne Lagerperson im lokalen Einzelplatzbetrieb ausgelegt. Transaktionen schützen eine einzelne Buchung vor Teilpersistenz, aber es gibt keine zusätzliche optimistische oder pessimistische Sperre gegen konkurrierende Bestandsänderungen. Gleichzeitige Buchungen sind daher nicht als sicher unterstützt.

Diese Grenzen sind für den lokalen Ein-Personen-MVP akzeptiert. Vor einem produktiven oder Mehrbenutzerbetrieb müssen insbesondere Sicherung/Wiederherstellung, versionierte Migrationen und konkurrierende Bestandsänderungen neu bewertet und umgesetzt werden.

## Daten- und Kontrollfluss: Inventur abgleichen

1. `StockMovementController.stocktake` erhält Produkt-ID, gezählten Bestand und Notiz; `StocktakeForm` validiert die Formulareingabe.
2. Der Controller ruft `StockMovementService.reconcileCount` auf; der Dienst startet `TransactionRunner.execute` und lädt das Produkt mit `ProductRepository.findById`.
3. Der Dienst weist archivierte Produkte und negative Zählwerte ab und vergleicht den gezählten mit dem gespeicherten Bestand.
4. Bei einer Abweichung erzeugt `Product.countStock` ein aktualisiertes Produkt. `StockMovementService` erzeugt die passende Bewegung und speichert erst das Produkt, dann die Bewegung innerhalb derselben Transaktion. Ohne Abweichung speichert der Dienst nichts.
5. Der Dienst gibt `Optional<StockMovement>` zurück; der Controller meldet die Korrektur oder die Übereinstimmung an die Präsentation.
6. Bei ungültiger Eingabe oder Speicherfehler wird kein erfolgreicher Zustand bestätigt; die Präsentation zeigt eine konkrete Meldung.

## Qualitätsanforderungen und architektonische Unterstützung

| Qualitätsanforderung | Architekturmechanismus | Trade-off / Grenze |
|---|---|---|
| NFR-01 Antwortzeit | Produkt- und Niedrigbestandsabfragen sind gezielte Datenbankabfragen mit passenden Indizes; der definierte 5.000-/20.000-Datensatz wurde innerhalb des Antwortzeitziels gemessen. | Der Messwert gilt für die dokumentierte lokale Testumgebung; andere Hardware und Mehrbenutzerbetrieb sind nicht abgedeckt. |
| NFR-02 Bestandsintegrität | Eine zentrale Domänenregel plus atomare Speicherung verhindern negative oder teilweise gebuchte Bestände. | Datenbanktransaktionen und Fehlerbehandlung müssen korrekt umgesetzt werden. |
| NFR-03 Datenpersistenz | Persistenz ist hinter Repository-Schnittstellen gekapselt und wird nicht durch flüchtigen UI-Zustand ersetzt. | Automatisierte Backups und ein Wiederherstellungsablauf sind nicht Teil des MVP; siehe Betriebsgrenzen. |
| NFR-04 verständliche Fehler | Domänen-/Anwendungsfehler werden an der Präsentationsgrenze in feldbezogene Rückmeldungen der Thymeleaf-Formulare umgesetzt. | Manuelle Abnahme der Fehlerhinweise steht noch aus. |
| NFR-05 Änderbarkeit und Testbarkeit | Paketgrenzen und Repository-Schnittstellen trennen Fachlogik von Darstellung und Speichertechnik. | Bei einer sehr kleinen App entsteht etwas Strukturaufwand; zusätzliche Schichten ohne konkreten Zweck werden vermieden. |

## Betrachtete Alternativen

- **Einfacher Monolith ohne Schichtengrenzen:** Weniger Startaufwand, aber Bestandsregeln könnten sich in UI und Datenzugriff verteilen. Das erschwert Tests und spätere Änderungen.
- **Microservices:** Unabhängige Bereitstellung und Skalierung wären möglich, bringen für einen einzelnen Entwickler und ein kleines Lager aber Netzwerk-, Deployment- und Datenkonsistenzaufwand ohne MVP-Nutzen.
- **Streng geschichteter modularer Monolith (gewählt):** Eine ausführbare Einheit mit expliziten Grenzen bietet für den MVP den passenden Kompromiss aus Einfachheit, Testbarkeit und Erweiterbarkeit.

## Offene Architekturentscheidungen

- Falls Hosting oder Mehrbenutzerbetrieb später in den Umfang kommt, PostgreSQL und passende Deployment-Optionen neu bewerten.

