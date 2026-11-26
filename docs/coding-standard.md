# StockFlow – Coding-Standard

> Für das Projekt vereinbart und im Maven-Build für die Formatierung erzwungen.

## Grundlage und Formatierung

- Java-Code folgt dem [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html).
- Die Formatierung wird mit `fmt-maven-plugin` und Google Java Format vereinheitlicht; `mvnw.cmd verify` prüft sie im Build.
- Einrückung erfolgt mit zwei Leerzeichen; Tabs werden nicht zur Einrückung verwendet.
- Java-Zeilen bleiben gemäß Google Java Style Guide innerhalb von 100 Zeichen, ausgenommen dort definierte Sonderfälle.
- Eine Anweisung pro Zeile; keine ungenutzten Imports und keine Wildcard-Imports.

## Benennung

- Packages: kleingeschrieben, z. B. `de.hsflensburg.stockflow.domain`.
- Klassen, Records und Enums: `UpperCamelCase`, z. B. `StockMovement`.
- Methoden und Felder: `lowerCamelCase`, z. B. `bookReceipt`.
- Konstanten: `UPPER_SNAKE_CASE`.
- Methoden benennen eine Tätigkeit; boolesche Abfragen verwenden verständliche Prädikate wie `isActive` oder `hasSufficientStock`.
- Abkürzungen werden nur verwendet, wenn sie im Fachkontext eindeutig sind, z. B. `SKU`.

## Entwurfs- und Qualitätsregeln

- UI/Page Controller koordinieren HTTP-Eingaben und Darstellung; sie enthalten keine Bestandsregeln.
- Domänenregeln liegen in `Product` und fachlich passenden Anwendungsdiensten. Repositories kapseln Persistenz.
- Bestand und Bewegung werden innerhalb derselben Transaktion gespeichert.
- Mutable Zustände werden soweit möglich gekapselt; Fachfehler werden als spezifische, verständliche Fehlerzustände behandelt.
- Öffentliche Klassen und Methoden erhalten kurze JavaDoc-Kommentare, wenn ihr Vertrag oder eine nicht offensichtliche Regel sonst unklar wäre. Kommentare wiederholen keinen selbsterklärenden Code.
- Keine Zugangsdaten, persönlichen Daten oder lokalen Datenbankdateien ins Git-Repository einchecken.

## Tests und Änderungen

- JUnit-Tests verwenden sprechende Namen und prüfen ein konkretes Verhalten.
- Neue oder geänderte Bestandsregeln benötigen passende Unit- oder Integrationstests und Verweise auf Requirements-IDs.
- Geschäftslogik wird unabhängig von der grafischen Oberfläche testbar gehalten.
- Änderungen an Anforderungen, die Architektur oder Datenmodell betreffen, werden in den passenden ADRs und der Traceability-Matrix nachgeführt.

## Durchsetzung

`mvnw.cmd com.spotify.fmt:fmt-maven-plugin:2.29:format` formatiert den Code; `mvnw.cmd verify` prüft die Formatierung im Maven-Lifecycle. Der Verifikationslauf am 26.11.2026 meldete 28 formatkonforme Java-Dateien.
