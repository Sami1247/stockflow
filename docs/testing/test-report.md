# StockFlow – Testbericht

## Automatisierter Lauf 5 – 11.12.2026

| Feld | Ergebnis |
|---|---|
| Softwarestand | `0.1.0-SNAPSHOT` mit erweiterten Webroutentests |
| Java-Laufzeit | OpenJDK 25.0.3 (Android Studio JBR); Kompilierung mit Zielversion Java 21 |
| Spring Boot | 4.1.3 |
| Build | Maven Wrapper 3.9.11, `mvnw.cmd clean verify` |
| Testdatenbank | H2 In-Memory, separates Testprofil |
| Ergebnis | 33 Tests, 33 bestanden, 0 fehlgeschlagen, 0 übersprungen; `BUILD SUCCESS` |
| Formatprüfung | 34 Java-Dateien geprüft, 0 nicht konform |

Zusätzlich zu den bisherigen Fach-, Transaktions-, CSV- und Sortiertests prüfen nun Webtests die Startseite und Hilfe, das Bearbeiten und Archivieren über die Webrouten, gültige und ungültige Zugangs-/Entnahmebuchungen sowie den Ausverkauft-Filter. Für einen reproduzierbaren `clean verify` wurde eine frische temporäre Kopie verwendet, weil OneDrive Dateien der Arbeitskopie gesperrt hatte.

## Manuelle Akzeptanztests durch Nutzerin – 11.12.2026

- **Ergebnis:** AT-01 bis AT-15 wurden laut Rückmeldung der Nutzerin manuell geprüft und bestanden.
- **Abdeckung:** Produktanlage, Duplikat- und Eingabevalidierung, Zugang, Entnahme, Niedrigbestand, Suche, Neustart-Persistenz, Archivierung, Produktbearbeitung, Sortierung, Inventurkorrekturen sowie Produkt- und Bewegungs-CSV in einer Tabellenkalkulation.
- **AT-09:** Die Archivierung ist eine optionale Could-Funktion; der manuelle Test wurde ebenfalls bestanden.

## Automatisierter Lauf 4 – 11.12.2026

| Feld | Ergebnis |
|---|---|
| Softwarestand | `0.1.0-SNAPSHOT`, einschließlich der Korrekturen an den Historien- und CSV-Tests |
| Java-Laufzeit | OpenJDK 25.0.3 (Android Studio JBR); Kompilierung mit Zielversion Java 21 |
| Spring Boot | 4.1.3 |
| Build | Maven Wrapper 3.9.11, `mvnw.cmd clean verify` |
| Testdatenbank | H2 In-Memory, separates Testprofil |
| Ergebnis | 29 Tests, 29 bestanden, 0 fehlgeschlagen, 0 übersprungen; `BUILD SUCCESS` |
| Formatprüfung | 34 Java-Dateien geprüft, 0 nicht konform |

Der vollständige Lauf umfasste Kompilierung, Unit-, Integrations-, Transaktions- und Webtests, JAR-Erstellung sowie die Formatprüfung. Wegen gesperrter Dateien und eines nicht ersetzbaren JARs in der OneDrive-Arbeitskopie wurde derselbe Projektstand in eine frische temporäre Kopie übernommen und dort mit `clean verify` erfolgreich gebaut. Die OneDrive-Dateisperre ist damit umgangen; sie ist kein Testfehler.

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

## UI-Systemdurchläufe AT-12 und AT-13 – 08.12.2026

Die beiden Abläufe wurden in der lokalen StockFlow-Weboberfläche mit einer separaten H2-Dateidatenbank unter `target/manual-acceptance-2026-12-08/db/stockflow` durchgespielt. Das ist ein beobachteter Systemcheck durch Codex, keine fachliche Abnahme durch eine Lagerperson.

### AT-12 – Suche, Niedrigbestandsfilter und Sortierung

- **Testdaten:** `AT12-CLAMP-A` (Bestand 2, Minimum 4), `AT12-CLAMP-B` (2, Minimum 2), `AT12-CLAMP-C` (4, Minimum 4) sowie `AT13-COUNT` (6, Minimum 3).
- **Ablauf/Ergebnis:** Suche `clamp` ergab genau die drei Clamp-Artikel. Der Filter „Niedrigbestand“ zeigte weiterhin genau diese drei; `AT13-COUNT` blieb ausgeschlossen.
- **Sortierung aufsteigend:** Clamp A (2), Clamp B (2), Clamp C (4). Bei gleichem Bestand wurde nach Produktname sortiert.
- **Sortierung absteigend:** Clamp C (4), Clamp A (2), Clamp B (2). Der Gleichstand blieb nach Produktname sortiert.
- **Sortierung nach Artikelnummer:** Clamp A, Clamp B, Clamp C.
- **Query-String:** Suche `q=clamp` und Filter `filter=low-stock` blieben bei allen drei Sortierungen erhalten. **Systemergebnis: bestanden.**
- **Fachliche Abnahme durch Lagerperson:** Ausstehend.

### AT-13 – Inventurkorrektur nach oben, nach unten und ohne Abweichung

- **Testdaten:** Neues Produkt `AT13-COUNT`; der Ausgangsbestand `8` wurde über einen Zugang von 8 Stück hergestellt.
- **Zählung 10:** Bestand wurde von 8 auf 10 gesetzt. Die Historie zeigte `Inventurkorrektur +2`, Notiz `Inventur: Zählung Regal A`, Zeitpunkt `08.12.2026 13:20:39`, Bestand danach 10.
- **Zählung 6:** Bestand wurde von 10 auf 6 gesetzt. Die Historie zeigte `Inventurkorrektur −4`, dieselbe Notiz, Zeitpunkt `08.12.2026 13:21:05`, Bestand danach 6.
- **Zählung 6 erneut:** Oberfläche meldete „Der gezählte Bestand stimmt bereits überein.“ Bestand blieb 6; die Historie blieb bei den zwei Korrekturen (zusätzlich zum vorbereitenden Zugang) unverändert. **Systemergebnis: bestanden.**
- **Vorbereitung der fachlichen Nachprüfung:** Danach wurde `AT13-COUNT` mit einem getrennt gekennzeichneten Zugang `+2` (`Vorbereitung Lagerabnahme AT-13`) auf Ausgangsbestand `8` zurückgestellt. Dieser Vorbereitungszugang gehört nicht zum oben ausgewerteten Systemdurchlauf; die laufende lokale Testinstanz ist damit für eine erneute Durchführung bereit.
- **Fachliche Abnahme durch Lagerperson:** Ausstehend.

## Historische offene Punkte nach den Systemdurchläufen vom 08.12.2026

Die folgenden Punkte waren nach den damaligen Systemdurchläufen noch offen. Die späteren manuellen Abnahmen und der erfolgreiche vollständige Build sind weiter oben in diesem Bericht dokumentiert.

- Fachliche Abnahme durch eine Lagerperson für AT-01 bis AT-13; die UI-Systemdurchläufe AT-08, AT-12 und AT-13 ersetzen diese nicht.
- AT-14 und AT-15 durch eine Lagerperson in einer Tabellenkalkulation öffnen und fachlich abnehmen.
- GitHub-Issue [#1](https://github.com/Sami1247/stockflow/issues/1) verfolgt die automatisierten CSV-Regressionstests und den Abgleich der Entwurfsdokumente.
- Die vollständige `verify`-Prüfung besteht wegen der Formatverstöße in 11 Java-Dateien noch nicht; siehe [Issue #5](https://github.com/Sami1247/stockflow/issues/5).
- Die manuelle Abnahme AT-01 bis AT-15 ist als eigener offener Arbeitsschritt in [Issue #6](https://github.com/Sami1247/stockflow/issues/6) erfasst.

## Automatisierter Maven-Testlauf – 08.12.2026

- **Umgebung:** Java 25.0.3 (Projektziel Java 21), Maven Wrapper 3.9.11, isolierte In-Memory-H2-Testdatenbank.
- **Ausführung:** `mvnw.cmd test` mit Mockito als Java-Agent, damit Mockito unter dem installierten JDK ohne Selbstanheften startet.
- **Ergebnis:** 27 Tests, 0 Fehler, 0 Fehlschläge, 0 übersprungen; Build erfolgreich.
- **Abdeckung:** `ProductTest` (7), `StockFlowHistoryOrderingTest` (1), `StockFlowIntegrationTest` (10), `StockFlowTransactionTest` (2), `StockFlowWebTest` (7).
- **Hinweis:** Beim ersten Testkompilieren fehlte `findAll()` im Test-Repository-Stub. Der Stub wurde ergänzt; der anschließende vollständige Lauf war erfolgreich.
- **CSV-Abnahme:** AT-14 und AT-15 sind manuelle Akzeptanztests und wurden in diesem Maven-Lauf nicht ausgeführt.

## Sauberer CSV-Test- und Paketierungslauf – 10.12.2026

- TC-21 und TC-22 prüfen Produktbestand und Bewegungshistorie, archivierte Produkte, UTF-8/BOM, Escaping, Formelneutralisierung, vorzeichenbehaftete Mengen, neueste Bewegung zuerst, Vollständigkeit und unveränderte gespeicherte Daten.
- **Branch/Commit:** `codex/csv-export-verification`, `92852b9`.
- **Umgebung/Aufruf:** GitHub-hosted Ubuntu, Temurin Java 21.0.13; `bash ./mvnw --batch-mode clean package`.
- **Ergebnis:** 29 Tests, 0 Fehler, 0 Fehlschläge, 0 übersprungen; JAR wurde erstellt; `BUILD SUCCESS`.
- **Lauf:** [GitHub Actions Run 1](https://github.com/Sami1247/stockflow/actions/runs/48549623660).
- **Abgrenzung:** Dies ist ein sauberer Test- und Paketierungslauf. `mvn verify` bleibt separat wegen `fmt:check` mit 11 nicht konformen Dateien offen (Issue #5). Die manuelle AT-14/AT-15-Prüfung in einer Tabellenkalkulation und die Lagerabnahme AT-01 bis AT-13 sind nicht durch diesen Lauf ersetzt.

## GitHub-Actions-Lauf – 10.12.2026

- **Branch/Commit:** `codex/github-actions-ci`, `ce699b6` (Ausgangsstand `c7c5cab`).
- **Umgebung:** GitHub-hosted Ubuntu Runner, Temurin Java 21.0.13, Maven Wrapper 3.9.11, isolierte H2-Testdatenbank.
- **Ergebnis Tests:** 27 Tests, 0 Fehler, 0 Fehlschläge, 0 übersprungen.
- **Ergebnis `verify`:** Der historische Lauf scheiterte damals an 11 Formatverstößen. Diese wurden im späteren Projektstand behoben; der erfolgreiche vollständige Java-21-Lauf wird separat ergänzt.
- **Abgrenzung:** Dieser historische CI-Lauf enthielt die später ergänzten CSV-Regressionstests TC-21 und TC-22 noch nicht.
- **Lauf:** [GitHub Actions Run 1](https://github.com/Sami1247/stockflow/actions/runs/48548056509).
