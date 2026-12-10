# StockFlow – Entwurfsprinzipien

## Modularität und hohe Kohäsion

Produktverwaltung und Lagerbewegungen haben getrennte Anwendungsdienste. Jede Klasse erhält eine eng umrissene Aufgabe: `Product` schützt Produkt- und Bestandsregeln, `StockMovement` dokumentiert eine Änderung, Services koordinieren Use Cases und Repositories kapseln Persistenz.

## Separation of Concerns und Information Hiding

Die Präsentation kennt nur die Anwendungsdienste und deren Ein- und Ausgaben. Sie greift nicht direkt auf Tabellen oder interne Bestandsregeln zu. `Product` ist ein unveränderlicher Java-Record: `receive`, `issue`, `countStock` und `archive` liefern jeweils ein aktualisiertes `Product` zurück, statt Bestandsfelder öffentlich veränderbar zu machen.

## SOLID: SRP, ISP und DIP

- **SRP:** Änderungen an Produktstammdaten und an der Buchungslogik sollen nicht dieselbe Klasse zur Änderung zwingen.
- **ISP:** `ProductRepository` und `StockMovementRepository` bieten getrennte, bedarfsgerechte Verträge statt eines großen Universal-Repositorys.
- **DIP:** Anwendungsdienste hängen von Repository- und Transaktionsschnittstellen ab. Datenbankadapter implementieren diese Schnittstellen.

## DRY und KISS

Gemeinsame Validierungsregeln werden an einer fachlich zentralen Stelle umgesetzt. Gleichzeitig wird der MVP auf einen Standort, eine Nutzerrolle und wenige Buchungstypen beschränkt. Es werden keine generischen Regel-Engines, Microservices oder Muster ohne konkreten Bedarf eingeführt.

## Muster und Abwägungen

- **Repository als Grenzmuster:** Es trennt den Domänen-/Anwendungscode vom konkreten Datenzugriff und unterstützt isolierte Tests.
- **Keine zusätzliche MVC-Infrastrukturentscheidung:** Die Präsentationsschicht kann bei Wahl eines passenden Webframeworks MVC-artig umgesetzt werden. Das Muster wird nicht zusätzlich im Domänenmodell nachgebildet.
- **Transaktionsmuster:** Eine Zugang- oder Entnahmebuchung ist eine atomare Anwendungseinheit; Produktbestand und Bewegungshistorie werden gemeinsam gespeichert.

