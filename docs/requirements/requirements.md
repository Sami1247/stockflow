# StockFlow – Anforderungen

> Anforderungsbaseline für den implementierten MVP. IDs sind projektweit eindeutig und werden bei späteren Änderungen nicht wiederverwendet.

## Stakeholder und Nutzerrollen

| Rolle | Interesse und Aufgaben |
|---|---|
| Lagerverantwortliche Person (primäre Nutzerrolle) | Produkte pflegen, Zugänge und Entnahmen erfassen, Bestand und Historie prüfen |
| Geschäftsleitung (Stakeholder) | Verlässlicher Überblick über verfügbare und knapp werdende Artikel |
| Entwicklerin / Betreuer | Verständliche, wartbare Lösung und nachvollziehbare Anforderungen, Entwurfs- und Testartefakte |

Im MVP gibt es eine Nutzerrolle ohne Anmeldung oder unterschiedliche Berechtigungen. Das hält die erste Version klein; spätere Rollenrechte wären eine separate Erweiterung.

## Produktkontext und Annahmen

- Das System verwaltet genau einen Standort und ein Lager.
- Die Webanwendung wird im MVP lokal auf einem Rechner von einer Person im Browser verwendet.
- Das fachliche Beispielszenario ist die fiktive FjordRad Fahrradwerkstatt in Flensburg, die Ersatzteile an einem Standort verwaltet; es besteht kein realer Auftraggeber.
- Der Bestand wird ausschließlich durch protokollierte Lagerbewegungen verändert.
- Ein neu angelegtes Produkt beginnt mit Bestand null. Ein vorhandener Anfangsbestand wird als Zugang nach REQ-03 erfasst.
- Ein Artikel wird über eine eindeutige Artikelnummer (SKU) identifiziert.
- Bestandsmengen sind ganze Zahlen größer oder gleich null.
- Die Oberfläche ist für den MVP deutschsprachig.
- Die akzeptierte Technologieentscheidung ist in ADR-04 dokumentiert. Hosting und Mehrbenutzerbetrieb bleiben außerhalb des MVP.

### Kontextfacetten

| Facette | Für StockFlow relevanter Kontext |
|---|---|
| Objekte | Fahrrad-Ersatzteile wie Schläuche, Bremsbeläge und Ketten, Artikelnummern (SKU), Bestandsmenge, Mindestbestand und Lagerbewegungen |
| Nutzer | Eine lagerverantwortliche Person der FjordRad Fahrradwerkstatt pflegt Ersatzteile und verbucht Wareneingänge sowie Entnahmen; die Geschäftsleitung benötigt einen verlässlichen Überblick |
| IT-Systeme | Für das MVP sind keine externen Systeme erforderlich. Zahlungs-, Lieferanten- und Buchhaltungssysteme sind ausgeschlossen. ADR-04 legt lokale dateibasierte H2-Persistenz fest. |
| Entwicklung | Individuelles Semesterprojekt mit versionierten Markdown-Artefakten, Code und Tests im GitHub-Repository gemäß Aufgabenstellung |

### Quellen und Erhebung der Anforderungen

Die Projektaufgabe ist die verbindliche Quelle für Abgabeform und Artefakte. Die Lagerverantwortliche Person ist die primäre Zielrolle; da kein realer Betrieb als Auftraggeber feststeht, beruhen die fachlichen Abläufe auf dem fiktiven FjordRad-Szenario und expliziten Annahmen über eine kleine Fahrradwerkstatt mit einem Lager. Die Anforderungen wurden anhand einer strukturierten Durchsicht der Use Cases geprüft und mit automatisierten Tests sowie den dokumentierten Systemchecks gegen die Implementierung abgeglichen. Eine Validierung der Arbeitsabläufe durch eine reale Lagerperson steht noch aus.

## Priorisierung

MoSCoW: **Must** ist nötig, damit der MVP seinen Kernnutzen erfüllt; **Should** verbessert den Nutzen deutlich; **Could** bleibt optional; **Won't** ist für den MVP ausgeschlossen. Die Kernversion umfasst die Must-Anforderungen. REQ-07 (Archivieren) bleibt eine optionale Erweiterung; die aktuelle Implementierung enthält diese Funktion zusätzlich zu den Kernabläufen.

| Requirement | Priorität | Begründung |
|---|---|---|
| REQ-01 | Must | Ohne eindeutig anlegbare Artikel kann keine verlässliche Bestandsführung stattfinden. |
| REQ-02 | Must | Nutzer müssen Produkte und verfügbaren Bestand im täglichen Ablauf finden können. |
| REQ-03 | Must | Wareneingänge müssen den Bestand nachvollziehbar erhöhen. |
| REQ-04 | Must | Entnahmen sind zentral; die Nicht-negativ-Regel verhindert unplausible Bestände. |
| REQ-05 | Must | Die Historie erklärt Bestandsänderungen und ist Grundlage der Nachvollziehbarkeit. |
| REQ-06 | Must | Die Erkennung knapper Artikel ist ein Kernnutzen gegenüber einer bloßen Produktliste. |
| REQ-07 | Could | Archivieren hält die aktive Liste übersichtlich, ist aber für den ersten durchgängigen Warenfluss nicht zwingend. |
| REQ-08 | Should | Ein gezählter Abgleich hilft, reale Zählabweichungen zu korrigieren, ohne die Änderungsspur zu verlieren. |
| REQ-09 | Should | Ein einfacher Datei-Export sichert Bestände und macht Daten für Tabellenkalkulationen nutzbar. |
| NFR-01 | Should | Eine schnelle Anzeige unterstützt die Bedienbarkeit; bei der MVP-Größe ist extreme Skalierbarkeit kein Ziel. |
| NFR-02 | Must | Fehlerhafte Bestandswerte würden den Hauptnutzen des Systems untergraben. |
| NFR-03 | Must | Ohne persistente Daten wären Produkte und Bewegungen nach einem Neustart verloren. |
| NFR-04 | Should | Konkrete Fehlerhinweise erleichtern die tägliche Bedienung und verhindern vermeidbare Eingabefehler. |
| NFR-05 | Should | Getrennte Bestandslogik ermöglicht verständliche Tests und spätere Änderungen im Semesterprojekt. |

## Funktionale Anforderungen und Akzeptanzkriterien

### REQ-01 – Produkt anlegen und bearbeiten (Must)

Die Lagerverantwortliche Person kann ein Produkt mit Artikelnummer, Name und Mindestbestand anlegen und diese Angaben später ändern.

**Akzeptanzkriterien**

- **AC-REQ-01-01:** Ein Produkt kann nur gespeichert werden, wenn Artikelnummer und Name nicht leer sind.
- **AC-REQ-01-02:** Eine bereits verwendete Artikelnummer wird abgewiesen und als verständlicher Fehler angezeigt.
- **AC-REQ-01-03:** Der Mindestbestand muss eine ganze Zahl größer oder gleich null sein.
- **AC-REQ-01-04:** Ein neu angelegtes Produkt beginnt mit Bestand null; Anfangsbestand wird ausschließlich über einen Zugang erfasst.
- **AC-REQ-01-05:** Änderungen an Produktstammdaten ändern keine bereits erfassten Lagerbewegungen.

### REQ-02 – Produkte und aktuellen Bestand anzeigen und suchen (Must)

Die Lagerverantwortliche Person kann eine Produktübersicht mit Kennzahlen zum aktiven Sortiment und den verfügbaren Einheiten ansehen. Sie kann eine Produktliste mit Artikelnummer, Name, aktuellem Bestand und Mindestbestand ansehen sowie nach Artikelnummer oder Name suchen.

**Akzeptanzkriterien**

- **AC-REQ-02-01:** Für jedes aktive Produkt werden die vier genannten Angaben angezeigt.
- **AC-REQ-02-02:** Die Suche findet aktive Produkte anhand eines beliebigen Teilstrings in Artikelnummer oder Name; Groß- und Kleinschreibung wird ignoriert.
- **AC-REQ-02-03:** Bei keiner Übereinstimmung wird ein leerer Suchzustand statt einer Fehlermeldung angezeigt.
- **AC-REQ-02-04:** Die Produktübersicht zeigt die Anzahl aktiver Produkte, die Summe ihrer verfügbaren Einheiten und die Anzahl aktiver Produkte am oder unter dem Mindestbestand. Diese Lagerkennzahlen bleiben auch bei einer gefilterten Produktsuche auf das gesamte aktive Sortiment bezogen.
- **AC-REQ-02-05:** Die Produktübersicht kann aktive Produkte nach allen Artikeln, Niedrigbestand und Bestand null filtern. Die Suche nach Artikelnummer oder Name kann mit jedem dieser Filter kombiniert werden.
- **AC-REQ-02-06:** Die Produktliste kann nach Name, Artikelnummer sowie Bestand auf- und absteigend sortiert werden. Suche und Bestandsfilter bleiben beim Sortieren erhalten.

### REQ-03 – Zugang erfassen (Must)

Die Lagerverantwortliche Person kann einen positiven Zugang für ein Produkt mit Menge, Zeitpunkt und optionaler Notiz erfassen.

**Akzeptanzkriterien**

- **AC-REQ-03-01:** Die Menge muss eine ganze Zahl größer als null sein.
- **AC-REQ-03-02:** Nach erfolgreicher Speicherung erhöht sich der aktuelle Bestand genau um die erfasste Menge.
- **AC-REQ-03-03:** Die Bewegung erscheint in der Historie des Produkts mit Typ, Menge, vom System gesetztem Zeitpunkt, optionaler Notiz und resultierendem Bestand.
- **AC-REQ-03-04:** Bei ungültiger Eingabe bleiben Bestand und Historie unverändert.

### REQ-04 – Entnahme erfassen (Must)

Die Lagerverantwortliche Person kann eine positive Entnahme für ein Produkt mit Menge, Zeitpunkt und optionaler Notiz erfassen.

**Akzeptanzkriterien**

- **AC-REQ-04-01:** Die Menge muss eine ganze Zahl größer als null sein.
- **AC-REQ-04-02:** Eine Entnahme wird abgewiesen, wenn ihre Menge größer als der aktuelle Bestand ist.
- **AC-REQ-04-03:** Bei einer abgewiesenen Entnahme bleiben Bestand und Historie unverändert.
- **AC-REQ-04-04:** Bei erfolgreicher Speicherung sinkt der Bestand genau um die erfasste Menge und die Bewegung erscheint in der Historie mit vom System gesetztem Zeitpunkt.

### REQ-05 – Bewegungsverlauf ansehen (Must)

Die Lagerverantwortliche Person kann für ein Produkt alle erfassten Zugänge, Entnahmen und Inventurkorrekturen chronologisch ansehen.

**Akzeptanzkriterien**

- **AC-REQ-05-01:** Jede Bewegung zeigt Typ, Änderungsrichtung und -menge, Zeitpunkt, optionale Notiz und den danach gültigen Bestand.
- **AC-REQ-05-02:** Neuere Bewegungen werden vor älteren angezeigt; bei gleichem Zeitpunkt entscheidet die Movement-ID als stabile sekundäre Sortierung.
- **AC-REQ-05-03:** Der Verlauf enthält keine nicht erfolgreich gespeicherten Bewegungen.
- **AC-REQ-05-04:** Die Produktübersicht zeigt die fünf zuletzt gespeicherten Bewegungen über alle Produkte hinweg mit Produkt, Bewegungsart, Richtung, Menge, Zeitpunkt und resultierendem Bestand. Ein Eintrag führt zur Detailseite des Produkts.

### REQ-06 – Artikel mit niedrigem Bestand erkennen (Must)

Die Lagerverantwortliche Person kann eine Übersicht der Produkte ansehen, deren aktueller Bestand kleiner oder gleich dem jeweiligen Mindestbestand ist.

**Akzeptanzkriterien**

- **AC-REQ-06-01:** Die Übersicht enthält alle aktiven Produkte, für die `aktueller Bestand <= Mindestbestand` gilt.
- **AC-REQ-06-02:** Produkte oberhalb ihres Mindestbestands erscheinen nicht in dieser Übersicht.
- **AC-REQ-06-03:** Die Anzeige aktualisiert sich nach einem erfolgreich erfassten Zugang, einer Entnahme oder einer Inventurkorrektur.
- **AC-REQ-06-04:** Für jedes Produkt in der Niedrigbestandsübersicht kann die Lagerverantwortliche Person direkt zur Zugangsbuchung dieses Produkts wechseln.

### REQ-07 – Produkt archivieren (Could)

Die Lagerverantwortliche Person kann ein nicht mehr verwendetes Produkt archivieren, ohne seine Bewegungshistorie zu löschen.

**Akzeptanzkriterien**

- **AC-REQ-07-01:** Archivierte Produkte erscheinen standardmäßig nicht in der aktiven Produktliste.
- **AC-REQ-07-02:** Ihre bisherige Historie bleibt lesbar.
- **AC-REQ-07-03:** Eine archivierte Produktnummer kann nicht erneut für ein anderes Produkt verwendet werden.

### REQ-08 – Gezählten Bestand abgleichen (Should)

Die Lagerverantwortliche Person kann den tatsächlich gezählten Bestand eines aktiven Produkts erfassen. Eine Abweichung wird als Inventurkorrektur mit Menge, Zeitpunkt, optionaler Notiz und resultierendem Bestand gespeichert.

**Akzeptanzkriterien**

- **AC-REQ-08-01:** Der gezählte Bestand muss eine ganze Zahl größer oder gleich null sein.
- **AC-REQ-08-02:** Bei einer Abweichung entspricht der neue Bestand genau dem gezählten Wert; die Differenz wird als Inventurkorrektur in derselben Transaktion mit dem Produkt gespeichert.
- **AC-REQ-08-03:** Eine Erhöhung und eine Verringerung durch Inventur werden in der Historie eindeutig als Korrektur mit Richtung, Differenz, Zeitpunkt, optionaler Notiz und neuem Bestand angezeigt.
- **AC-REQ-08-04:** Stimmt der gezählte Bestand bereits mit dem gespeicherten Bestand überein, bleibt die Historie unverändert und die Oberfläche bestätigt die Übereinstimmung.
- **AC-REQ-08-05:** Archivierte Produkte können nicht inventarisiert werden.

### REQ-09 – Bestände und Bewegungshistorie als CSV exportieren (Should)

Die Lagerverantwortliche Person kann Daten lokal herunterladen, um Bestände zu sichern oder in einer Tabellenkalkulation weiterzuverwenden.

- **AC-REQ-09-01:** Der Produkt-CSV-Export enthält alle aktiven und archivierten Produkte mit Artikelnummer, Name, aktuellem Bestand, Mindestbestand und Status.
- **AC-REQ-09-02:** Der Bewegungs-CSV-Export enthält die vollständige Historie aktiver und archivierter Produkte mit Artikelnummer, Produktname, Bewegungsart, vorzeichenbehafteter Menge, UTC-Zeitpunkt, Notiz und Bestand danach.
- **AC-REQ-09-03:** Beide Dateien sind UTF-8-kodiert, verwenden ein Semikolon als Trennzeichen und sind in Tabellenkalkulationen lesbar.
- **AC-REQ-09-04:** Der Export verändert keine Produkt- oder Bewegungsdaten; Textwerte werden CSV-sicher maskiert und vor Tabellenformeln geschützt.
- **Abgrenzung:** CSV-Import, Bestellungen, Lieferanten und externe Integrationen sind nicht Bestandteil dieser Anforderung.
## Qualitätsanforderungen

### NFR-01 – Antwortzeit (Should)

Bei einem lokalen Testdatensatz mit bis zu 5.000 aktiven Produkten und bis zu 20.000 Bewegungen werden Produktliste, Suche und Niedrigbestandsansicht in mindestens 95 % von jeweils 100 Messungen innerhalb von 1 Sekunde angezeigt. Pro Operation erfolgen vor den Messungen 10 Aufwärmanfragen. Bei der Messung werden Rechner, Datenbestand und Messmethode dokumentiert.

### NFR-02 – Bestandsintegrität (Must)

Jede erfolgreich gespeicherte Lagerbewegung ändert den Bestand genau einmal. Abgewiesene Bewegungen verändern weder Bestand noch Historie. Der Bestand eines Produkts ist zu keinem Zeitpunkt negativ.

### NFR-03 – Datenpersistenz (Must)

Nach einem ordnungsgemäßen Neustart sind alle gespeicherten Produkte und Lagerbewegungen weiterhin verfügbar.

### NFR-04 – Verständliche Eingabefehler (Should)

Für jede im Akzeptanztest aufgeführte ungültige oder nicht ausführbare Eingabe zeigt die deutschsprachige Oberfläche eine konkrete Fehlermeldung, die das betroffene Feld oder die verletzte Regel nennt. Bestand und Historie bleiben dabei unverändert.

### NFR-05 – Änderbarkeit und Testbarkeit (Should)

Die Bestandsregeln sind von Darstellung und Persistenz getrennt. Automatisierte Tests können Zugang, Entnahme, Nicht-negativ-Bestand, Mindestbestand und SKU-Eindeutigkeit ohne grafische Oberfläche prüfen.

## Zentrale Use Cases

### UC-01 – Lagerzugang buchen

- **Primärer Akteur:** Lagerverantwortliche Person
- **Vorbedingung:** Das Produkt ist aktiv.
- **Ablauf:** Produkt auswählen → Zugangsmenge und optionale Notiz eingeben → Eingabe validieren → Bewegung speichern → Bestand und Historie aktualisieren.
- **Alternativen:** Menge ungültig oder Produkt nicht aktiv: Vorgang ablehnen, verständlichen Fehler anzeigen und keine Daten ändern.
- **Ergebnis:** Bestand und Bewegungshistorie enthalten den erfolgreichen Zugang.

### UC-02 – Lagerentnahme buchen

- **Primärer Akteur:** Lagerverantwortliche Person
- **Vorbedingung:** Das Produkt ist aktiv.
- **Ablauf:** Produkt auswählen → Entnahmemenge und optionale Notiz eingeben → Eingabe und verfügbaren Bestand prüfen → Bewegung speichern → Bestand und Historie aktualisieren.
- **Alternativen:** Menge ungültig oder größer als der Bestand: Vorgang ablehnen, verständlichen Fehler anzeigen und keine Daten ändern.
- **Ergebnis:** Bestand und Bewegungshistorie enthalten die erfolgreiche Entnahme; der Bestand bleibt nicht-negativ.

## Traceability-Anker für die nächsten Artefakte

| Requirement | Zentraler Entwurf / Architektur | Vorgesehene Tests |
|---|---|---|
| REQ-01 | Produktmodell, Produktverwaltung | Pflichtfelder, SKU-Eindeutigkeit, Mindestbestand |
| REQ-02 | Produktabfrage und Suche | Suchtreffer, leere Treffer, Bestandsanzeige |
| REQ-03 | Lagerbewegungsdienst, Zugangsbuchung | positiver Zugang, ungültige Menge, Historie |
| REQ-04 | Lagerbewegungsdienst, Entnahmebuchung | gültige Entnahme, Nullbestandgrenze, atomare Ablehnung |
| REQ-05 | Bewegungsverlauf | chronologische Reihenfolge und gespeicherte Werte |
| REQ-06 | Niedrigbestandsabfrage | Grenze gleich Mindestbestand und oberhalb der Grenze |
| REQ-07 | Produktarchivierung | Archivstatus und Erhalt der Historie |
| REQ-08 | Bestandsabgleich, Inventurkorrekturbewegung | Abweichung in beide Richtungen, Nullbestand, Übereinstimmung, Archivstatus |
| REQ-09 | CSV-Download für Produktbestand und Bewegungshistorie | Dateiinhalte, archivierte Produkte, UTF-8/Semikolon, unveränderte Daten |

## Validierung der Requirements

Vor der Umsetzung prüfen wir die Anforderungen anhand folgender Kriterien:

- **Vollständigkeit:** Die Must-Anforderungen decken Produktpflege, Bestandsänderungen, Historie und Niedrigbestandsanzeige ab.
- **Eindeutigkeit:** Begriffe wie Zugang, Entnahme, Bestand und Mindestbestand werden gleichbleibend verwendet; Mengen sind ganzzahlig.
- **Prüfbarkeit:** Jede funktionale Anforderung besitzt konkrete Akzeptanzkriterien; Qualitätsanforderungen nennen messbare Grenzwerte oder prüfbare Bedingungen.
- **Konsistenz:** Der Bestand wird nur durch erfolgreiche Bewegungen geändert; die Regel des nicht-negativen Bestands gilt in allen Use Cases.
- **Traceability:** REQ-IDs werden in Use Cases, User Stories, Architektur, Design, Code und Tests wiederverwendet.

Die erste Validierung erfolgt als strukturierter Review der Dokumente und der beiden zentralen Abläufe UC-01 und UC-02. Annahmen über reale Arbeitsabläufe bleiben sichtbar, bis sie mit einer Zielperson geprüft werden können.

