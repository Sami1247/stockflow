# ADR-01: Modularer Monolith mit Schichten

- **Status:** Akzeptiert
- **Datum:** 2026-11-02
- **Bezieht sich auf:** NFR-02, NFR-05

## Kontext

StockFlow ist ein individuelles Semesterprojekt mit einem Lager, einer Nutzerrolle und einem begrenzten Funktionsumfang. Die Bestandsregeln müssen zentral durchgesetzt und ohne grafische Oberfläche testbar sein. Die Anwendung soll trotzdem als lauffähiger, strukturierter Code umgesetzt werden.

## Entscheidung

Wir strukturieren StockFlow als modularen Monolithen mit Präsentations-, Anwendungs-, Domänen- und Persistenzgrenzen. Diese Bereiche sind logische Java-Paketgrenzen (`web`, `application`, `domain`, `persistence`) innerhalb eines Maven-Projekts; getrennte Maven- oder JPMS-Module werden nicht verwendet. `config` ist ein ergänzendes technisches Paket für Zeitquelle und Demo-Initialisierung, keine zusätzliche Anwendungsschicht. Die Pakete werden gemeinsam gestartet und als eine Einheit ausgeliefert. Fachregeln hängen nicht von UI- oder Persistenzimplementierungen ab.

## Betrachtete Alternativen

- **Unstrukturierter Monolith:** Einfacher Beginn, aber schwächere Abhängigkeitsgrenzen und höheres Risiko verteilter Fachlogik.
- **Microservices:** Klare Prozessgrenzen und unabhängige Skalierung, aber unnötiger Aufwand für Deployment, Kommunikation und Datenkonsistenz im MVP.

## Konsequenzen

- **Positiv:** Bestandsregeln können isoliert getestet werden; UI und Persistenz lassen sich unabhängig austauschen; eine gemeinsame Auslieferung bleibt einfach.
- **Negativ:** Es entsteht mehr Struktur als in einem einzelnen Skript; Schnittstellen und Schichten müssen diszipliniert eingehalten werden.
- **Begrenzung:** Es werden keine Services separat betrieben und keine zusätzliche Infrastruktur für Service Discovery oder Nachrichtenvermittlung eingeführt.
