# StockFlow – Use Cases

## Use-Case-Diagramm

```mermaid
usecaseDiagram
actor "Lagerverantwortliche Person" as Staff
Staff --> (Produkte verwalten)
Staff --> (Produkte suchen und Bestand ansehen)
Staff --> (Lagerzugang buchen)
Staff --> (Lagerentnahme buchen)
Staff --> (Bewegungsverlauf ansehen)
Staff --> (Niedrigbestand ansehen)
Staff --> (Produkt archivieren)
Staff --> (Inventur durchführen)
```

## UC-01 – Lagerzugang buchen

| Feld | Beschreibung |
|---|---|
| Ziel | Bestand eines aktiven Produkts nach einem Wareneingang erhöhen und die Änderung nachvollziehbar speichern (REQ-03, REQ-05) |
| Primärer Akteur | Lagerverantwortliche Person |
| Beteiligte / Interessen | Geschäftsleitung möchte einen korrekten Bestand; die Nutzerin möchte die Buchung schnell und eindeutig erfassen. |
| Auslöser | Ware ist eingetroffen und soll in den Bestand aufgenommen werden. |
| Vorbedingungen | Das Produkt ist im System vorhanden und aktiv. |
| Nachbedingung bei Erfolg | Bestand ist um die Zugangsmenge erhöht; eine Zugangsbuchung mit systemgesetztem Zeitpunkt steht in der Produkthistorie. |
| Nachbedingung bei Fehler | Bestand und Historie sind unverändert. |
| Priorität | Must |

### Hauptablauf

1. Die Nutzerin öffnet ein aktives Produkt.
2. Sie wählt „Zugang buchen“.
3. Das System zeigt Eingabefelder für Menge und optionale Notiz.
4. Die Nutzerin gibt eine positive ganze Zahl und optional eine Notiz ein.
5. Das System validiert die Eingabe.
6. Das System setzt den Buchungszeitpunkt, speichert eine Zugangsbuchung und erhöht den Bestand um genau diese Menge.
7. Das System zeigt den aktualisierten Bestand und die neue Bewegung in der Historie an.

### Alternativen und Fehlerfälle

- **4a – Menge fehlt, ist null, negativ oder keine ganze Zahl:** Das System zeigt einen verständlichen Fehler; es speichert keine Bewegung.
- **5a – Produkt wurde zwischenzeitlich archiviert:** Das System weist die Buchung ab; es ändert weder Bestand noch Historie.
- **6a – Speichern schlägt fehl:** Das System zeigt einen Fehler und bestätigt die Buchung nicht als erfolgreich; Bestand und Historie bleiben konsistent.

## UC-02 – Lagerentnahme buchen

| Feld | Beschreibung |
|---|---|
| Ziel | Bestand eines aktiven Produkts nach einer Entnahme verringern, ohne einen negativen Bestand zu erzeugen (REQ-04, REQ-05) |
| Primärer Akteur | Lagerverantwortliche Person |
| Beteiligte / Interessen | Geschäftsleitung möchte korrekte Bestände; die Nutzerin möchte eine Entnahme sicher buchen können. |
| Auslöser | Ein oder mehrere Artikel werden aus dem Lager entnommen. |
| Vorbedingungen | Das Produkt ist im System vorhanden und aktiv. |
| Nachbedingung bei Erfolg | Bestand ist um die Entnahmemenge verringert; eine Entnahmebuchung mit systemgesetztem Zeitpunkt steht in der Produkthistorie. |
| Nachbedingung bei Fehler | Bestand und Historie sind unverändert; der Grund der Ablehnung ist sichtbar. |
| Priorität | Must |

### Hauptablauf

1. Die Nutzerin öffnet ein aktives Produkt.
2. Sie wählt „Entnahme buchen“.
3. Das System zeigt den aktuellen Bestand und Eingabefelder für Menge sowie optionale Notiz.
4. Die Nutzerin gibt eine positive ganze Zahl ein.
5. Das System prüft die Eingabe und vergleicht die Menge mit dem aktuellen Bestand.
6. Das System setzt den Buchungszeitpunkt, speichert eine Entnahmebuchung und verringert den Bestand um genau diese Menge.
7. Das System zeigt den aktualisierten Bestand und die neue Bewegung in der Historie an.

### Alternativen und Fehlerfälle

- **4a – Menge fehlt, ist null, negativ oder keine ganze Zahl:** Das System zeigt einen verständlichen Fehler; es speichert keine Bewegung.
- **5a – Entnahmemenge ist größer als der aktuelle Bestand:** Das System weist die Entnahme ab und zeigt den verfügbaren Bestand; es verändert weder Bestand noch Historie.
- **5b – Produkt wurde zwischenzeitlich archiviert:** Das System weist die Buchung ab; es verändert weder Bestand noch Historie.
- **6a – Speichern schlägt fehl:** Das System bestätigt die Buchung nicht als erfolgreich und hinterlässt keinen teilweise geänderten Bestand.

## UC-03 – Niedrigbestand prüfen

| Feld | Beschreibung |
|---|---|
| Ziel | Artikel finden, deren Bestand eine Nachbestellprüfung erforderlich macht (REQ-02, REQ-06) |
| Primärer Akteur | Lagerverantwortliche Person |
| Beteiligte / Interessen | Geschäftsleitung möchte knappe Artikel erkennen; die Nutzerin möchte die Übersicht schnell prüfen. |
| Auslöser | Die Nutzerin möchte prüfen, welche Produkte knapp sind. |
| Vorbedingungen | Es sind Produkte im System vorhanden. |
| Nachbedingung bei Erfolg | Die Übersicht entspricht den gespeicherten Beständen und Mindestbeständen. |
| Nachbedingung bei leerem Ergebnis | Das System zeigt einen leeren Zustand; Daten bleiben unverändert. |
| Priorität | Must |

### Hauptablauf

1. Die Nutzerin öffnet die Niedrigbestandsübersicht.
2. Das System sucht aktive Produkte, deren Bestand kleiner oder gleich dem Mindestbestand ist.
3. Das System zeigt alle passenden Produkte mit Artikelnummer, Name, Bestand und Mindestbestand.

### Alternative

- **2a – Kein aktives Produkt erfüllt die Regel:** Das System zeigt einen leeren Zustand mit verständlichem Hinweis.

## UC-04 – Inventur durchführen

| Feld | Beschreibung |
|---|---|
| Ziel | Gezählt und gespeichert vorhandene Menge abgleichen und eine Differenz nachvollziehbar korrigieren (REQ-05, REQ-08) |
| Primärer Akteur | Lagerverantwortliche Person |
| Auslöser | Eine physische Zählung eines Artikels wurde abgeschlossen. |
| Vorbedingungen | Das Produkt ist vorhanden und aktiv. |
| Nachbedingung bei Erfolg | Der gespeicherte Bestand entspricht dem gezählten Bestand; eine nötige Differenz ist als Inventurkorrektur in der Historie gespeichert. |
| Nachbedingung bei Fehler | Bestand und Historie sind unverändert; der Grund der Ablehnung ist sichtbar. |
| Priorität | Should |

### Hauptablauf

1. Die Nutzerin öffnet ein aktives Produkt und den Bereich „Inventur“.
2. Sie trägt den gezählten Bestand als nicht-negative ganze Zahl ein und ergänzt bei Bedarf eine Notiz.
3. Das System vergleicht den gezählten Wert mit dem gespeicherten Bestand.
4. Bei einer Abweichung speichert das System die Differenz als Inventurkorrektur und aktualisiert den Produktbestand innerhalb derselben Transaktion.
5. Das System bestätigt den Abgleich und zeigt die Korrektur im Bewegungsverlauf an.

### Alternativen und Fehlerfälle

- **2a – Bestand fehlt oder ist negativ:** Das System zeigt einen konkreten Hinweis; Bestand und Historie bleiben unverändert.
- **3a – Gezählt und gespeichert stimmen überein:** Das System bestätigt die Übereinstimmung und erstellt keine unnötige Bewegung.
- **3b – Produkt ist archiviert:** Das System weist die Inventur ab; Bestand und Historie bleiben unverändert.
- **4a – Speichern schlägt fehl:** Bestand und Historie bleiben durch die gemeinsame Transaktion konsistent.

## UC-05 – Lagerdaten als CSV exportieren

| Feld | Beschreibung |
|---|---|
| Ziel | Bestandsdaten sichern und Bewegungshistorie weiterverwenden (REQ-09) |
| Primärer Akteur | Lagerverantwortliche Person |
| Auslöser | Die Person wählt einen der CSV-Downloads in der Produktübersicht. |
| Vorbedingungen | Die Anwendung ist gestartet; Produktdaten können auch leer sein. |
| Nachbedingung bei Erfolg | Eine CSV-Datei mit den vollständigen angeforderten Daten wird heruntergeladen; gespeicherte Daten bleiben unverändert. |
| Priorität | Should |

### Hauptablauf

1. Die Person wählt „Bestand als CSV“ oder „Bewegungshistorie als CSV“.
2. Die Anwendung liest alle aktiven und archivierten Produkte beziehungsweise alle Bewegungen.
3. Die Anwendung erzeugt eine UTF-8-CSV-Datei mit Semikolon-Trennzeichen und liefert sie als Download.

### Alternativen und Fehlerfälle

- **2a – Keine Daten vorhanden:** Die Datei enthält die Spaltenüberschrift und keine Datensätze.
- **3a – Text enthält Trennzeichen oder Anführungszeichen:** CSV-Escaping erhält den ursprünglichen Zellinhalt; Tabellenformeln aus Textfeldern werden neutralisiert.
