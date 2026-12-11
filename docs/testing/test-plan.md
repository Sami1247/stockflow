# StockFlow – Testplan

> Stand 11.12.2026: TC-01 bis TC-26 sind automatisiert ausgeführt. TC-23 bis TC-26 ergänzen die Webrouten für Startseite/Hilfe, Bearbeiten/Archivieren, Zugang/Entnahme und den Ausverkauft-Filter. AT-01 und AT-13 wurden manuell durch die Nutzerin geprüft; die separate fachliche Abnahme durch eine Lagerperson für AT-01 bis AT-15 steht noch aus. Test-IDs bleiben projektweit eindeutig.

## Ziel und Umfang

Der Testplan prüft, dass die Muss-Anforderungen von StockFlow erfüllt werden und dass Bestandsregeln bei gültigen und ungültigen Eingaben konsistent bleiben. Der MVP umfasst Produktverwaltung, Zugang, Entnahme, Inventurabgleich, Verlauf, Suche, Sortierung und Niedrigbestandsübersicht. Archivierung nach REQ-07 wird als optionale Erweiterung getrennt ausgewiesen.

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
| TC-16 | Web/Integration | Produktsuche und Niedrigbestandsfilter mit Name-, SKU- und Bestandsortierung kombinieren | Nur passende Niedrigbestandsprodukte erscheinen; Reihenfolge entspricht jeder gewählten Sortierung und Suche/Filter bleiben erhalten. | REQ-02 |
| TC-17 | Integration | Gezählt höheren und danach niedrigeren Bestand abgleichen | Produktbestand entspricht jeweils der Zählung; Richtung, positive Differenz, Notiz und `balanceAfter` werden als `COUNT_UP`/`COUNT_DOWN` gespeichert. | REQ-05, REQ-08, NFR-02 |
| TC-18 | Integration | Inventur ohne Abweichung abschließen | Bestand und Bewegungshistorie bleiben unverändert; der Use Case meldet keine Korrekturbewegung. | REQ-08 |
| TC-19 | Web/Integration | Negativen gezählten Bestand und Inventur eines archivierten Produkts abweisen | Bestand und Historie bleiben unverändert; die Oberfläche leitet mit einer verständlichen Rückmeldung zurück. | REQ-08, NFR-02, NFR-04 |
| TC-20 | Integration | Fehler beim Speichern einer Inventurkorrektur simulieren | Transaktion rollt die Bestandsänderung zurück; die Historie erhält keinen Teileintrag. | REQ-08, NFR-02 |
| TC-21 | Web/Integration | Produktbestand als CSV mit aktiven und archivierten Produkten exportieren | Alle Produkte erscheinen einmal mit vollständigen Feldern; UTF-8/BOM, Semikolon und Formelneutralisierung sind korrekt; Daten bleiben unverändert. | REQ-09 |
| TC-22 | Web/Integration | Vollständige Bewegungs-CSV exportieren, einschließlich Sonderzeichen in Notizen | Alle Bewegungen aktiver und archivierter Produkte erscheinen neueste zuerst; CSV-Escaping, Bewegungsrichtung und Bestand danach sind korrekt. | REQ-05, REQ-09 |
| TC-23 | Web | Startseite und Hilfe aufrufen | `/` leitet zur Produktübersicht weiter; `/help` rendert die StockFlow-Hilfe und FAQ. | NFR-04 |
| TC-24 | Web/Integration | Produktdaten über das Bearbeitungsformular ändern und anschließend archivieren | Name und Mindestbestand ändern sich; Bestand und Historie bleiben erhalten; archivierter Status wird gesetzt. | REQ-01, REQ-05, REQ-07 |
| TC-25 | Web/Integration | Zugang und Entnahme über die Formulare buchen sowie null und eine überhöhte Entnahme absenden | Gültige Buchungen ändern Bestand und Historie; ungültige Mengen ändern beides nicht. | REQ-03, REQ-04, REQ-05, NFR-02 |
| TC-26 | Web | Ausverkauft-Filter anwenden | Produkte mit Bestand null erscheinen; Produkte mit verfügbarem Bestand fehlen. | REQ-02, REQ-06 |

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

