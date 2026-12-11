# StockFlow

StockFlow ist eine lokale Lagerverwaltung für die fiktive FjordRad Fahrradwerkstatt in Flensburg. Der MVP verwaltet Ersatzteile an einem Standort. Produkte, Zugänge und Entnahmen werden in einer lokalen H2-Datenbank gespeichert. Jede erfolgreiche Bestandsänderung bleibt als Bewegung nachvollziehbar.

## Voraussetzungen

- Java 21 oder neuer (Java 21 ist das Projekt-Ziel)
- Maven 3.9 oder der mitgelieferte Maven Wrapper

Prüfe in PowerShell mit `java -version`, ob Java verfügbar ist. Falls Java über Android Studio installiert, aber nicht im PATH liegt, setze für das aktuelle Terminal:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

## Starten

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternativ mit installiertem Maven:

```powershell
mvn spring-boot:run
```

Für die vorzeigbare Demo startest du in PowerShell mit `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"` und öffnest `http://localhost:8082/products`. Das Demo-Profil legt sieben plausible Fahrrad-Ersatzteile samt Beispielbeständen an und speichert sie in der separaten Datenbank `data/stockflow-demo`. Der Webserver ist in beiden Profilen auf `127.0.0.1` gebunden und nur vom lokalen Rechner erreichbar. Die normale Datenbank `data/stockflow` bleibt davon unberührt. Demo-Daten werden nur dann initial angelegt, wenn die Demo-Datenbank leer ist.

## Funktionen

- Produkte anlegen, bearbeiten und nach Artikelnummer oder Name suchen.
- Die Produktliste nach Name, Artikelnummer oder Bestand sortieren; Suche und Bestandsfilter bleiben erhalten.
- Zugänge und Entnahmen mit optionaler Notiz buchen.
- Inventurzählungen mit dem gespeicherten Bestand abgleichen; Abweichungen werden als eigene Bewegung protokolliert.
- Verfügbaren Bestand und chronologische Bewegungshistorie ansehen.
- Produkte am oder unter ihrem Mindestbestand finden.
- Produkte optional archivieren; ihre Bewegungshistorie bleibt lesbar.
- In der Lagerübersicht aktive Produkte, Niedrigbestände und verfügbare Einheiten zusammengefasst sehen.
- Die Produktliste nach Niedrigbestand oder ausverkauften Artikeln filtern und die Filter mit der Suche kombinieren.
- Die zuletzt gebuchten Lagerbewegungen direkt in der Produktübersicht nachvollziehen.
- Aktive und archivierte Produktbestände sowie die vollständige Bewegungshistorie als UTF-8-CSV mit Semikolon-Trennung herunterladen.
- Eine Hilfe-Seite zu den Lagerabläufen lesen (`/help`).

Der Bestand startet bei jedem neuen Produkt bei null. Ein vorhandener Anfangsbestand wird als Zugang gebucht. Entnahmen, die den vorhandenen Bestand überschreiten, werden abgewiesen.

## Tests

```powershell
.\mvnw.cmd test
```

Die Tests verwenden eine separate In-Memory-H2-Datenbank. Die lokale Dateidatenbank wird dabei nicht verändert.

Der Maven-Surefire-Testlauf startet Mockito als Java-Agent. Das sorgt auch unter neueren JDK-Versionen für einen stabilen Teststart.

`.\mvnw.cmd com.spotify.fmt:fmt-maven-plugin:2.29:format` formatiert den Java-Code. `.\mvnw.cmd verify` führt zusätzlich die Formatierungsprüfung nach Google Java Style aus.

Die Ergebnisse automatisierter Tests, der Neustartprüfung und der NFR-01-Antwortzeitmessung stehen in [`docs/testing/test-report.md`](docs/testing/test-report.md). Die manuellen Akzeptanztests AT-01 bis AT-15 wurden am 11.12.2026 von der Projektverantwortlichen geprüft und als bestanden dokumentiert; die Einzelergebnisse stehen in [`docs/testing/acceptance-tests.md`](docs/testing/acceptance-tests.md). Die persönliche Projektreflexion wird in [`reflexion.md`](reflexion.md) festgehalten.

## Projektstruktur

- `src/main/java/.../domain`: Fachregeln und Domänenobjekte
- `src/main/java/.../application`: Anwendungsfälle und Repository-Verträge
- `src/main/java/.../persistence`: JPA-Adapter und H2-Persistenz
- `src/main/java/.../web`: Spring-MVC-Controller und Formulare
- `src/main/resources/templates`: Thymeleaf-Seiten
- `src/test`: Unit- und Integrationstests
- `docs`: Anforderungen, Architektur, Entwurf, Tests und Projektmanagement

## KI-Nutzung

Der Einsatz generativer KI ist in [`ki-nutzung.md`](ki-nutzung.md) festgehalten. Die Projektverantwortliche prüft und erklärt alle übernommenen Artefakte und Änderungen.

