# StockFlow – Testplan

> Stand 26.11.2026: Kernlogik, Persistenz und Weboberfläche sind implementiert. TC-01 bis TC-15 wurden ausgeführt; TC-11 und TC-13 sind als Systemprüfungen dokumentiert. Die manuelle Akzeptanz durch eine Person steht noch aus. Test-IDs bleiben projektweit eindeutig.

## Ziel und Umfang

Der Testplan prüft, dass die Muss-Anforderungen von StockFlow erfüllt werden und dass die Bestandsregeln bei gültigen und ungültigen Eingaben konsistent bleiben. Der MVP umfasst Produktverwaltung, Zugang, Entnahme, Verlauf, Suche und Niedrigbestandsübersicht. Archivierung nach REQ-07 wird als optionale Erweiterung getrennt ausgewiesen.

## Teststufen

| Stufe | Prüft | Geplante Mittel |
|---|---|---|
| Unit-Tests | Fachregeln in `Product`, `StockMovement` und Anwendungsdiensten ohne Browser und Datenbank | JUnit 5, feste Eingaben und erwartete Ergebnisse |
| Integrationstests | Spring-Anwendung, JPA-Repositories, H2-Schema, Constraints und Transaktionsgrenzen | Spring Boot Test mit isolierter Testdatenbank |
| Manuelle Akzeptanztests | Durchgängige Abläufe aus Sicht der lagerverantwortlichen Person | `acceptance-tests.md`, lokale Weboberfläche und dokumentierte Testdaten |
| System-/Qualitätstests | Persistenz nach Neustart und Antwortzeit-Ziel NFR-01 | Lokaler Start mit dokumentierter Umgebung und reproduzierbarem Datensatz |

## Automatisierte Testfälle

| ID | Stufe | Prüffall | Erwartetes Ergebnis | Anforderungen |
|---|---|---|---|---|
| TC-01 | Unit | Pflichtfelder und Mindestbestand eines Produkts validieren | Leere SKU/Name und negativer Mindestbestand werden abgewiesen. | REQ-01, NFR-04 |
| TC-02 | Integration | Doppelte SKU speichern, während das erste Produkt aktiv ist | Speicherung wird durch die Produktregel/Constraint abgewiesen; vorhandenes Produkt bleibt unverändert. | REQ-01 |
| TC-03 | Unit | Neues Produkt anlegen | `currentStock` beginnt bei null. | REQ-01 |
| TC-04 | Integration | Zugang mit gültiger Menge buchen | Bestand steigt genau um die Menge; eine Bewegung mit Typ, Zeitpunkt und `balanceAfter` ist vorhanden. | REQ-03, REQ-05, NFR-02 |
| TC-05 | Unit | Zugang mit null, negativer, gebrochener oder fehlender Menge buchen | Eingabe wird abgewiesen; Produktbestand und Historie ändern sich nicht. | REQ-03, NFR-04 |
| TC-06 | Integration | Gültige Entnahme buchen | Bestand sinkt genau um die Menge; genau eine erfolgreiche Bewegung wird gespeichert. | REQ-04, REQ-05, NFR-02 |
| TC-07 | Integration | Entnahme größer als aktueller Bestand | Vorgang wird abgewiesen; Bestand und Historie bleiben unverändert. | REQ-04, NFR-02 |
| TC-08 | Unit/Integration | Grenze der Niedrigbestandsregel prüfen | Produkt mit Bestand gleich Mindestbestand erscheint; Produkt oberhalb des Mindestbestands nicht. | REQ-06 |
| TC-09 | Integration | Teiltextsuche nach SKU und Name mit unterschiedlicher Groß-/Kleinschreibung | Passende aktive Produkte werden gefunden; nicht passende Produkte fehlen. | REQ-02 |
| TC-10 | Integration | Produkt archivieren, Historie öffnen und SKU erneut vergeben | Produkt ist nicht mehr in der aktiven Liste; Historie bleibt lesbar; SKU kann nicht erneut vergeben werden. Optionaler Fall. | REQ-07 |
| TC-11 | System/Integration | Produkte und Bewegungen speichern, Anwendung neu starten und erneut lesen | Bestand und Historie sind nach dem Neustart erhalten. | NFR-03 |
| TC-12 | Integration | Fehler beim Speichern einer Buchung simulieren | Transaktion rollt zurück; Produktbestand und Bewegungshistorie enthalten keine Teiländerung. | REQ-03, REQ-04, NFR-02 |
| TC-13 | System/Performance | Produktliste, Suche und Niedrigbestandsabfrage mit 5.000 Produkten und 20.000 Bewegungen messen; je Operation 10 Aufwärm- und danach 100 Messanfragen ausführen | Mindestens 95 % der 100 Messungen je Operation liegen innerhalb 1 Sekunde; Rechner und Datensatz sind dokumentiert. | NFR-01 |
| TC-14 | Integration | Zwei Bewegungen mit identischem Zeitstempel wiederholt aus der Historie lesen | Die Reihenfolge bleibt bei identischem Zeitstempel stabil und wird anhand der Movement-ID sekundär bestimmt. | REQ-05 |
| TC-15 | Integration | Bewegungshistorie lesen, nachdem die Buchungstransaktion beendet ist | Verlauf und Bewegungsdaten sind ohne offene Persistenzsitzung verfügbar. | REQ-05, NFR-03, NFR-05 |

## Testdaten

- Produkt `SKU-100`, Name `Kupferkabel`, Mindestbestand `5`.
- Produkt `SKU-200`, Name `Kabelbinder`, Mindestbestand `10`.
- Ein neu angelegtes Produkt hat Bestand `0`.
- Mengen sind ganze Zahlen; Tests verwenden unter anderem `0`, `-1`, `1`, exakt den Bestand und Bestand plus eins.
- Jeder Test erhält isolierte Daten. Integrationstests setzen die H2-Testdatenbank zwischen Testfällen zurück.

## Eintritts- und Abschlusskriterien

**Eintritt:** Requirement-IDs sind stabil; der zugehörige Use Case und die erwarteten Ergebnisse sind dokumentiert; die Implementierung ist für den jeweiligen Testfall vorhanden.

**Abschluss:** Alle Muss-Testfälle laufen erfolgreich; es gibt keine offenen Fehler, die Datenintegrität oder Kernabläufe verletzen; fehlgeschlagene Tests und Fehler werden in GitHub-Issues nachvollziehbar verfolgt. Für NFR-01 wird der Messbericht mit Hardware, Datensatz und Ergebnis abgelegt.

## Testbericht

Ausführungsdatum, Softwarestand, Testumgebung, Ergebnisse und offene Fälle stehen in `docs/testing/test-report.md`.
