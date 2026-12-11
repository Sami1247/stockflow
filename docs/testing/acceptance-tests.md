# StockFlow – Manuelle Akzeptanztests

> AT-01 bis AT-15 wurden am 11.12.2026 von der Nutzerin manuell geprüft und als bestanden bestätigt. AT-08 wurde zusätzlich als lokaler Systemcheck über HTTP ausgeführt. AT-12 und AT-13 wurden am 08.12.2026 außerdem als UI-Systemdurchlauf in einer isolierten lokalen H2-Datenbank ausgeführt (siehe Testbericht).

## AT-01 – Produkt mit Anfangsbestand null anlegen

- **Bezieht sich auf:** REQ-01, REQ-02, US-01
- **Vorbereitung:** Keine Produkte mit SKU `SKU-100` vorhanden.
- **Eingaben:** SKU `SKU-100`, Name `Kupferkabel`, Mindestbestand `5`.
- **Schritte:** Produkt anlegen und danach die Produktliste öffnen.
- **Erwartetes Ergebnis:** Produkt wird gespeichert und angezeigt; aktueller Bestand ist `0`, Mindestbestand `5`. Die Produktübersicht zeigt ein aktives Produkt, null verfügbare Einheiten und ein Produkt am oder unter Mindestbestand.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden; Anlage und Anzeige des Anfangsbestands wurden als funktionsfähig bestätigt.

## AT-02 – Doppelte Artikelnummer ablehnen

- **Bezieht sich auf:** REQ-01, US-01
- **Vorbereitung:** Produkt `SKU-100` ist aktiv.
- **Eingaben:** Neues Produkt mit SKU `SKU-100`, Name `Ersatzkabel`, Mindestbestand `2`.
- **Schritte:** Zweites Produkt speichern.
- **Erwartetes Ergebnis:** Speicherung wird mit verständlichem Hinweis auf die bereits verwendete SKU abgelehnt; Produktliste und vorhandener Bestand bleiben unverändert.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-03 – Zugang buchen und nachvollziehen

- **Bezieht sich auf:** REQ-03, REQ-05, US-03
- **Vorbereitung:** Produkt `SKU-100` hat Bestand `0`.
- **Eingaben:** Zugang `12`, Notiz `Erstlieferung`.
- **Schritte:** Zugang buchen; Produktübersicht und Produkthistorie öffnen.
- **Erwartetes Ergebnis:** Bestand ist `12`. Die Historie und die Übersicht „Letzte Bewegungen“ zeigen Zugang, Menge `12`, vom System gesetzten Zeitpunkt, Notiz und resultierenden Bestand `12`.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-04 – Gültige Entnahme buchen

- **Bezieht sich auf:** REQ-04, REQ-05, US-04
- **Vorbereitung:** Produkt `SKU-100` hat Bestand `12`.
- **Eingaben:** Entnahme `3`, Notiz `Materialausgabe`.
- **Schritte:** Entnahme buchen; Bestand und Historie prüfen.
- **Erwartetes Ergebnis:** Bestand ist `9`. Die Historie und die Übersicht „Letzte Bewegungen“ enthalten eine Entnahme über `3` mit resultierendem Bestand `9`.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-05 – Entnahme über Bestand ablehnen

- **Bezieht sich auf:** REQ-04, NFR-02, US-04
- **Vorbereitung:** Produkt `SKU-100` hat Bestand `9`; Anzahl vorhandener Bewegungen notieren.
- **Eingaben:** Entnahme `10`.
- **Schritte:** Entnahme speichern; Bestand und Historie erneut prüfen.
- **Erwartetes Ergebnis:** Das System lehnt die Entnahme ab und zeigt den verfügbaren Bestand `9`; Bestand bleibt `9`, die Historie erhält keinen neuen Eintrag.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-06 – Niedrigbestand und Bestandsfilter prüfen

- **Bezieht sich auf:** REQ-02, REQ-06, US-05
- **Vorbereitung:** Produkt A hat Mindestbestand `9` und Bestand `9`; Produkt B hat Mindestbestand `9` und Bestand `10`; Produkt C hat Bestand `0`.
- **Schritte:** In der Produktübersicht den Filter „Niedrigbestand“ und anschließend „Ausverkauft“ auswählen. Danach zusätzlich nach dem Namen von Produkt C suchen.
- **Erwartetes Ergebnis:** „Niedrigbestand“ zeigt A und C, nicht B. „Ausverkauft“ zeigt nur C. Die kombinierte Suche findet C; die Lagerkennzahlen bleiben auf das gesamte aktive Sortiment bezogen.
- **Zusatzschritt:** In der Niedrigbestandsansicht bei Produkt A „Zugang buchen“ auswählen.
- **Zusatz-Ergebnis:** Die Detailseite von A öffnet sich direkt am Bereich zur Zugangsbuchung.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-07 – Teiltextsuche ohne Beachtung der Groß-/Kleinschreibung

- **Bezieht sich auf:** REQ-02, US-02
- **Vorbereitung:** Aktive Produkte `Kupferkabel` und `Kabelbinder` sind vorhanden.
- **Eingaben:** Suchtext `KABEL`.
- **Schritte:** Suchtext in der Produktliste eingeben.
- **Erwartetes Ergebnis:** Beide passenden aktiven Produkte werden angezeigt; Produkte ohne Teiltreffer fehlen. Die Lagerkennzahlen bleiben auf das gesamte aktive Sortiment bezogen und ändern sich durch die Suche nicht.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-08 – Daten nach Neustart erhalten

- **Bezieht sich auf:** NFR-03, US-03, US-04
- **Vorbereitung:** `SKU-100` hat einen gespeicherten Bestand und mindestens eine Bewegung.
- **Schritte:** Anwendung ordnungsgemäß beenden, erneut starten und Produkt sowie Historie öffnen.
- **Erwartetes Ergebnis:** Bestand und alle zuvor gespeicherten Bewegungen sind unverändert vorhanden.
- **Systemcheck:** Am 26.11.2026 über die lokale HTTP-Oberfläche mit separater H2-Dateidatenbank ausgeführt. Produktname, Bestand `7` und Bewegungsnotiz waren nach geordnetem Neustart sichtbar.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-09 – Archivierung erhält Historie (optional, Could)

- **Bezieht sich auf:** REQ-07, US-06
- **Vorbereitung:** `SKU-100` hat Bestand und mindestens eine Bewegung.
- **Schritte:** Produkt archivieren; aktive Liste und Historie öffnen.
- **Erwartetes Ergebnis:** Produkt ist nicht in der aktiven Liste; Historie bleibt lesbar; SKU kann nicht erneut vergeben werden.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden. Archivierung ist eine optionale Could-Funktion.

## AT-10 – Produktdaten bearbeiten, ohne Bestand und Historie zu ändern

- **Bezieht sich auf:** REQ-01, REQ-05
- **Vorbereitung:** `SKU-100` hat Bestand `12` und mindestens eine gespeicherte Bewegung.
- **Eingaben:** Name `Kupferkabel fein`, Mindestbestand `6`.
- **Schritte:** Produktdaten bearbeiten und danach Bestand sowie Produkthistorie öffnen.
- **Erwartetes Ergebnis:** Name und Mindestbestand sind aktualisiert; Bestand bleibt `12`; die vorhandenen Bewegungen sind unverändert.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-11 – Ungültige Zugangseingabe ablehnen

- **Bezieht sich auf:** REQ-03, NFR-02, NFR-04
- **Vorbereitung:** `SKU-100` hat einen bekannten Bestand und eine bekannte Anzahl von Bewegungen.
- **Eingaben:** Zugang mit Menge `0`.
- **Schritte:** Zugang speichern und Bestand sowie Historie erneut prüfen.
- **Erwartetes Ergebnis:** Eine konkrete Fehlermeldung erscheint; Bestand und Historie bleiben unverändert.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-12 – Suche, Filter und Sortierung kombinieren

- **Bezieht sich auf:** REQ-02, US-02
- **Vorbereitung:** Drei aktive Produkte mit „clamp“ im Namen liegen am oder unter ihrem Mindestbestand; ihre Bestände sind `2`, `2` und `4`. Ein viertes Produkt ohne „clamp“ liegt über seinem Mindestbestand.
- **Schritte:** Nach `clamp` suchen, den Filter „Niedrigbestand“ auswählen und nacheinander nach Bestand aufsteigend, Bestand absteigend und Artikelnummer sortieren.
- **Erwartetes Ergebnis:** Die drei passenden Produkte bleiben in der Liste, das vierte fehlt. Die Reihenfolge folgt der gewählten Sortierung; bei gleichem Bestand entscheidet der Produktname. Suchbegriff und Filter bleiben beim Wechsel der Sortierung erhalten.
- **Systemdurchlauf:** Am 08.12.2026 in der lokalen Weboberfläche mit separater H2-Datenbank ausgeführt; Ergebnis und Testdaten stehen im Testbericht.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-13 – Inventurkorrektur nachvollziehen

- **Bezieht sich auf:** REQ-05, REQ-08, US-07
- **Vorbereitung:** Ein aktives Produkt hat gespeicherten Bestand `8`.
- **Schritte:** Inventur mit gezähltem Bestand `10` und Notiz `Zählung Regal A` abschließen. Danach eine zweite Zählung mit Bestand `6` und derselben Notiz abschließen. Zum Schluss erneut `6` zählen.
- **Erwartetes Ergebnis:** Der Bestand wird zuerst auf `10`, danach auf `6` gesetzt. Die Historie zeigt eine Erhöhung um `2` und eine Verringerung um `4`, jeweils mit Notiz, Zeitpunkt und Bestand danach. Die dritte Zählung bestätigt die Übereinstimmung und fügt keine Bewegung hinzu.
- **Systemdurchlauf:** Am 08.12.2026 in der lokalen Weboberfläche mit separater H2-Datenbank ausgeführt; Ergebnis und Testdaten stehen im Testbericht.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden; Inventurkorrekturen nach oben und unten sowie eine erneute Zählung ohne Abweichung wurden als funktionsfähig bestätigt.

## AT-14 – Produktbestand als CSV sichern

- **Bezieht sich auf:** REQ-09, US-08
- **Vorbereitung:** Es gibt mindestens ein aktives und ein archiviertes Produkt mit unterschiedlichen Bestands- und Mindestbestandswerten.
- **Schritte:** „Bestand als CSV“ herunterladen und Datei in einer Tabellenkalkulation öffnen.
- **Erwartetes Ergebnis:** UTF-8-Datei mit Semikolon-Trennung und BOM; jede aktive und archivierte SKU erscheint genau einmal mit Name, aktuellem und Mindestbestand sowie Status. Der Export verändert keine Daten.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.

## AT-15 – Bewegungshistorie als CSV sichern

- **Bezieht sich auf:** REQ-05, REQ-09, US-08
- **Vorbereitung:** Aktive und archivierte Produkte besitzen Zugangs-, Entnahme- und, falls vorhanden, Inventurbewegungen; mindestens eine Notiz enthält ein Anführungszeichen oder Semikolon.
- **Schritte:** „Bewegungshistorie als CSV“ herunterladen und Datei in einer Tabellenkalkulation öffnen.
- **Erwartetes Ergebnis:** Jede gespeicherte Bewegung erscheint genau einmal, neueste zuerst, mit SKU, Produktname, Bewegungsart, vorzeichenbehafteter Menge, UTC-Zeitpunkt, korrekt maskierter Notiz und Bestand danach. Die Datei ist UTF-8 mit Semikolon-Trennung; gespeicherte Daten bleiben unverändert.
- **Manuelle Prüfung durch Nutzerin (11.12.2026):** Bestanden.
