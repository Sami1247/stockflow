# Dokumentation der KI-Nutzung

## Verwendetes Werkzeug

OpenAI Codex wurde als Programmier- und Dokumentationsassistent eingesetzt.

## Verwendungszwecke

- Durchsicht der Projektanforderungen und Abgleich von Requirements, Architektur, Entwurf und Tests.
- Erstellung und Überarbeitung von Markdown-Artefakten.
- Erstellung des Spring-Boot-Projektgerüsts, von Domänen- und Anwendungslogik, JPA-Adaptern, Weboberfläche, Tests und README.
- Analyse und Behebung eines Lazy-Loading-Fehlers beim Lesen der Bewegungshistorie nach Ende der Buchungstransaktion; Ergänzung eines Regressionstests.
- Vorbereitung eines isolierten 5.000-Produkte-/20.000-Bewegungen-Datensatzes und Auswertung der Antwortzeiten für NFR-01.
- Recherche in offizieller Spring-Boot-Dokumentation zu Starter-Abhängigkeiten und Versionskoordinaten.

## Sinngemäße Prompts

- „Untersuche die Projektunterlagen und stimme Anforderungen, Architektur, Entwurf und Tests aufeinander ab.“
- „Implementiere StockFlow entsprechend den akzeptierten ADRs: Java, Spring Boot, Thymeleaf, JPA und lokale H2-Persistenz.“
- „Ergänze Produktpflege, Zugang und Entnahme mit transaktionaler Bestandsführung sowie Tests und Startdokumentation.“

## Prüfung durch die Projektverantwortliche

Die generierten Inhalte müssen von der Projektverantwortlichen fachlich geprüft, lokal ausgeführt und verstanden werden. Insbesondere sind Build- und Testergebnisse, Bedienungsabläufe und Transaktionslogik zu bestätigen. Die Projektverantwortliche ergänzt nach eigener Prüfung ihre Erfahrungen und übernimmt die Verantwortung für den abgegebenen Inhalt.
