# ADR-04: Java-Webanwendung mit Spring Boot und Thymeleaf

- **Status:** Akzeptiert
- **Datum:** 2026-11-02
- **Bezieht sich auf:** REQ-01 bis REQ-07, NFR-01 bis NFR-05, ADR-01

## Kontext

Für StockFlow wird eine konkrete Technologie benötigt. Die Anwendung braucht Formulare und Übersichten, relationale Persistenz, prüfbare Bestandsregeln und automatisierbare Tests. Die Entwicklerin hat bereits mit C# und Python gearbeitet. Sie möchte zugleich ein im deutschen Backend-/Enterprise-Umfeld erkennbares CV-Projekt erstellen, ohne ein separates Frontend und Backend betreiben zu müssen.

Ein Stellenanzeigen-Snapshot von Jobriver aus März 2026 zählt in seinem Bestand von 8.119 aktiven IT-Anzeigen Python, Java und JavaScript zu den am häufigsten genannten Technologien. Das ist ein einzelner Jobbörsen-Datensatz und keine vollständige Marktstatistik; er zeigt aber, dass Java eine plausible CV-Wahl für dieses Ziel ist.

## Entscheidung

Wir verwenden folgenden Stack:

- **Sprache:** Java 21.
- **Anwendungsrahmen:** Spring Boot 4.1.x als modularer Monolith.
- **Weboberfläche:** Spring MVC und Thymeleaf mit serverseitigem HTML-Rendering.
- **Persistenz:** Spring Data JPA und lokale dateibasierte H2-Datenbank.
- **Tests:** JUnit 5 über die Spring-Boot-Testabhängigkeiten.
- **Build:** Maven mit Maven Wrapper.

Produkte und Bewegungen erhalten eigene Domänen- und Anwendungsdienste. Controller/Page-Handler koordinieren nur HTTP-Anfragen und Darstellung; sie enthalten keine Bestandsregeln. JPA-Repositorys implementieren die fachlichen Repository-Schnittstellen. Eine dateibasierte Datenbank hält Daten über Neustarts hinweg, ohne dass für den lokalen Projektstart ein separater Datenbankserver nötig ist. Da das MVP kein Login enthält, bindet die lokale Einzelplatzanwendung im Standard- und Demo-Profil an `127.0.0.1` (`server.address`); Zugriffe von anderen Rechnern sind nicht vorgesehen.

## Betrachtete Alternativen

- **C# mit ASP.NET Core Razor Pages, EF Core und SQLite:** Sehr gute und risikoarme Wahl, da C# bereits bekannt ist. Ein deutscher Stellenanzeigen-Snapshot vom März 2026 führt Java in seiner Top-10 häufiger als C#; daraus lässt sich aber kein vollständiger Vergleich des Arbeitsmarkts ableiten.
- **Python mit FastAPI:** Geeignet für API-first-Backends; automatische OpenAPI-Dokumentation und Validierung sind vorhanden. Eine umfangreichere Oberfläche müsste zusätzlich aufgebaut oder bewusst serverseitig ergänzt werden.
- **JavaScript/TypeScript mit React und Node:** Starke Wahl für Frontend-/Full-Stack-Ziele, aber zwei Anwendungsschichten und ein zusätzlicher Build-/Toolingpfad erhöhen den Aufwand. Eine Portaloberfläche würde zudem stärker an TrackPilot erinnern.

## Konsequenzen

- **Positiv:** Java/Spring Boot signalisiert eine verbreitete Backend-/Enterprise-Richtung; serverseitiges Thymeleaf hält die Weboberfläche im selben Projekt; Spring Data JPA bindet die relationalen Entitäten an die Persistenz; JUnit unterstützt die geforderten automatisierten Tests.
- **Negativ:** Java und Spring Boot müssen im Projektverlauf zusätzlich vertieft werden. H2 ist für lokale Einzelplatznutzung einfach, aber bei einem gehosteten Mehrbenutzerbetrieb wäre PostgreSQL oder ein anderer Server-SQL-Speicher geeigneter.
- **Begrenzung:** Keine React-SPA, keine Microservices, kein Login und keine externen Integrationen im MVP. Ein späterer PostgreSQL-Betrieb bleibt eine Erweiterung.
- **Prüfung:** `./mvnw test` beziehungsweise `mvnw.cmd test` startet die Tests; die README dokumentiert den lokalen Start mit persistenter H2-Datei.

## Noch offene Entscheidungen

- Deployment über den lokalen Einzelplatzbetrieb hinaus wird nicht festgelegt.
- Ein späterer Wechsel zu PostgreSQL wird erst bewertet, falls Hosting oder gleichzeitiger Mehrbenutzerbetrieb zum Projektumfang wird.
- Automatisierte Backups und ein Wiederherstellungsablauf sind nicht Bestandteil des MVP.
- Es gibt keine versionierten Datenbankmigrationen; Hibernate aktualisiert das Schema aktuell über `ddl-auto=update`.
- Transaktionen verhindern Teilpersistenz einer Buchung, bieten aber keine zusätzliche Sperre gegen gleichzeitig ausgeführte Bestandsbuchungen. Die Anwendung unterstützt daher fachlich den Ein-Personenbetrieb.

## Quellen zur Technologieauswahl

- [Jobriver IT-Arbeitsmarkt-Report Deutschland, März 2026](https://jobriver.de/it-arbeitsmarkt-report/2026-03?pdf=1) – Jobriver-eigener Snapshot aktiver Stellenanzeigen, Methodik und Grenzen sind im Report genannt.
- [Spring Boot Projektseite](https://spring.io/projects/spring-boot) – aktuelle Version und Projektmerkmale.
- [Spring-Anleitung: Spring MVC und Thymeleaf](https://spring.io/guides/gs/serving-web-content/) – serverseitig gerenderte Weboberfläche.
- [Spring Boot Systemanforderungen](https://docs.spring.io/spring-boot/system-requirements.html) – kompatible Java-Versionen.

