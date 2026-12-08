# StockFlow – Testbericht

## Automatisierter Lauf 1 – 26.11.2026

| Feld | Ergebnis |
|---|---|
| Softwarestand | `0.1.0-SNAPSHOT` |
| Java-Laufzeit | OpenJDK 25.0.3; Quellcodeziel Java 21 |
| Spring Boot | 4.1.3 |
| Build | Maven Wrapper 3.9.11 |
| Testdatenbank | H2 In-Memory, separates Testprofil |
| Ergebnis | 19 Tests, 19 bestanden, 0 fehlgeschlagen, 0 übersprungen |

### Abdeckung

- **7 Unit-Tests:** Pflichtfelder, Mindestbestand, Startbestand null, Zugänge, Entnahmen, Schutz vor negativem Bestand, Bearbeitung von Produktdaten und Archivstatus.
- **7 Integrations-/Historientests:** Buchung und Verlauf, abgewiesene Entnahme, Suche und Niedrigbestandsgrenze, doppelte SKU, Archivierung mit erhaltener Historie, Produktbearbeitung ohne Bestandsänderung sowie stabile Reihenfolge bei gleichen Zeitstempeln.
- **1 Transaktionstest:** Ein simulierter Fehler beim Speichern der Bewegung rollt die Bestandsänderung zurück.
- **4 Webtests:** Produktliste und Formular, erfolgreiche Neuanlage mit Historienseite, Feldvalidierung sowie Archiv- und Niedrigbestandsansicht.

Nach diesem Lauf waren Neustart-Persistenz, die NFR-01-Messung sowie manuelle Akzeptanztests noch offen.

## Automatisierter Lauf 3 – 08.12.2026

| Feld | Ergebnis |
|---|---|
| Softwarestand | `0.1.0-SNAPSHOT` mit Sortierung und Inventurabgleich |
| Java-Laufzeit | OpenJDK 25.0.3; Quellcodeziel Java 21 |
| Spring Boot | 4.1.3 |
| Build | Maven Wrapper 3.9.11 |
| Testdatenbank | H2 In-Memory, separates Testprofil |
| Ergebnis | `mvnw.cmd test`: 27 Tests, 27 bestanden, 0 fehlgeschlagen, 0 übersprungen |
| Formatprüfung | `fmt:check`: 30 Java-Dateien verarbeitet, 0 nicht konform |

### Abdeckung

- Sortierung nach Bestand auf- und absteigend sowie nach Artikelnummer, kombiniert mit Suche und Niedrigbestandsfilter.
- Inventurkorrektur nach oben und unten mit Prüfung von Richtung, Differenz, Notiz und resultierendem Bestand.
- Inventur ohne Abweichung, negativer Zählwert und archiviertes Produkt.
- Webdarstellung und gültiges Absenden einer Inventurkorrektur.
- Transaktionsrollback bei einem simulierten Fehler beim Speichern der Inventurbewegung.
- Veraltete Leerzustands-Erwartung im Webtest an den aktuellen Text „Dein Lager ist startklar“ angepasst.

Der Testlauf brauchte in dieser Java-25-Umgebung den bereits lokal vorhandenen Mockito-Core-Agenten, damit Surefire ihn nicht dynamisch an die Test-JVM anhängen muss.

### Paketierung

Der vollständige Maven-Aufruf `mvnw.cmd verify` führte die Tests erfolgreich aus, brach danach aber bei der JAR-Erstellung ab: `target/stockflow-0.1.0-SNAPSHOT.jar` ist in dieser OneDrive-Arbeitskopie als schreibgeschützter Reparse-Point eingebunden. Der separate Testlauf und die separate Formatprüfung waren erfolgreich; das JAR wurde in diesem Lauf nicht neu erstellt.

## Automatisierter Lauf 2 – 26.11.2026

Der vollständige Befehl `mvnw.cmd -q verify` lief erfolgreich. **20 Tests bestanden, 0 fehlgeschlagen, 0 übersprungen.** Zusätzlich waren alle 28 Java-Dateien formatkonform. Ein zusätzlicher Integrationstest prüft, dass die Bewegungshistorie nach Ende der Buchungstransaktion gelesen werden kann.

## Systemprüfungen – 26.11.2026

### TC-11 / AT-08 – Neustart-Persistenz

- **Ergebnis:** Bestanden. Ein Produkt und ein Zugang über `7` Stück wurden in eine separate H2-Datei geschrieben. Nach geordnetem Beenden und erneutem Start waren Produktname, Bestand und Bewegungsnotiz weiterhin auf der Produktdetailseite sichtbar (HTTP 200).
- **Umgebung:** Java 25.0.3, Spring Boot 4.1.3, H2 2.4.240; isolierte Datei `target/persistence-check3/db`.

### TC-13 – Antwortzeit mit Zieldatensatz

- **Datensatz:** Genau 5.000 aktive Produkte und 20.000 Bewegungen in einer isolierten H2-Datei. Davon hatten 1.250 Produkte Bestand gleich Mindestbestand; 3.750 lagen darüber.
- **Messmethode:** Je 10 Aufwärm- und 100 Messanfragen pro Webansicht; die vollständige HTTP-Antwort wurde jeweils gelesen. Das 95. Perzentil wurde nach Nearest-Rank bestimmt.
- **Rechner:** Intel Core 5 120U, 12 logische Prozessoren, 15,7 GB Arbeitsspeicher; Java 25.0.3, Windows; lokaler HTTP-Aufruf.
- **Messwertdatei:** [Aggregierte Messwerte](performance-results.json).

| Ansicht | Messungen | p95 | Mittelwert | Maximum | Unter 1 Sekunde |
|---|---:|---:|---:|---:|---:|
| Produktliste | 100 | 153,9 ms | 111,1 ms | 173,4 ms | 100/100 |
| Suche (`PERF-42`) | 100 | 21,4 ms | 17,4 ms | 23,7 ms | 100/100 |
| Niedrigbestandsansicht | 100 | 35,1 ms | 30,7 ms | 37,6 ms | 100/100 |

**Bewertung:** NFR-01 ist für diese lokale Umgebung und diesen Datensatz erfüllt. Die Messung ist ein einzelner Lauf und keine Aussage über andere Rechner oder gehosteten Mehrbenutzerbetrieb.

## Noch ausstehend

- Manuelle Akzeptanztests AT-01 bis AT-07 und AT-09 bis AT-13 mit einer Person durchführen. AT-08 ist als Systemcheck ausgeführt; die manuelle Abnahme steht ebenfalls noch aus.
- GitHub-Issue-Verweise ergänzen, sobald Remote-Repository und Issue-Board eingerichtet sind.

