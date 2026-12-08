# StockFlow – User Stories

Akzeptanzkriterien sind im Given/When/Then-Format formuliert. Die REQ-IDs verbinden die Stories mit den fachlichen Anforderungen.

## US-01 – Produktstammdaten pflegen (REQ-01)

**Als** lagerverantwortliche Person **möchte ich** Produkte mit eindeutiger Artikelnummer und Mindestbestand pflegen, **damit** ich die Artikel im Lager zuverlässig unterscheiden und verwalten kann.

- **AC-US01-01:** Gegeben, ich erfasse Artikelnummer, Name und einen gültigen Mindestbestand; wenn ich speichere; dann wird das Produkt mit Bestand null angelegt.
- **AC-US01-02:** Gegeben, eine Artikelnummer ist bereits vergeben; wenn ich ein weiteres Produkt mit derselben Nummer speichere; dann wird es abgewiesen und die doppelte Nummer genannt.
- **AC-US01-03:** Gegeben, ein Pflichtfeld ist leer oder der Mindestbestand ungültig; wenn ich speichere; dann erhalte ich einen Hinweis und es wird kein Produkt angelegt.
- **AC-US01-04:** Gegeben, ein Produkt wurde mit Bestand null angelegt; wenn ich einen Anfangsbestand erfassen möchte; dann buche ich diesen als Zugang mit einer eigenen Bewegung.

## US-02 – Bestand finden (REQ-02)

**Als** lagerverantwortliche Person **möchte ich** Produkte suchen und ihren aktuellen Bestand sehen, **damit** ich schnell weiß, was verfügbar ist.

- **AC-US02-01:** Gegeben, Produkte sind vorhanden; wenn ich die Produktliste öffne; dann sehe ich Artikelnummer, Name, Bestand und Mindestbestand.
- **AC-US02-02:** Gegeben, ein Produkt passt zu meiner Suche nach Artikelnummer oder Namensbestandteil; wenn ich den Suchbegriff eingebe; dann wird dieses Produkt unabhängig von Groß- und Kleinschreibung angezeigt.
- **AC-US02-03:** Gegeben, kein Produkt passt; wenn ich danach suche; dann sehe ich einen leeren Zustand und keine irreführende Fehlermeldung.
- **AC-US02-04:** Gegeben, ich habe eine Produktsuche oder einen Bestandsfilter gewählt; wenn ich die Sortierung ändere; dann bleiben Suche und Filter erhalten und die Treffer werden in der gewählten Reihenfolge angezeigt.

## US-03 – Wareneingang verbuchen (REQ-03, REQ-05)

**Als** lagerverantwortliche Person **möchte ich** einen Wareneingang als Zugang verbuchen, **damit** der angezeigte Bestand aktuell und die Änderung nachvollziehbar ist.

- **AC-US03-01:** Gegeben, ein aktives Produkt und eine positive ganze Menge; wenn ich den Zugang speichere; dann steigt der Bestand genau um diese Menge.
- **AC-US03-02:** Gegeben, ein Zugang wurde erfolgreich gespeichert; wenn ich die Produkthistorie öffne; dann sehe ich Typ, Menge, vom System gesetzten Zeitpunkt, optionale Notiz und resultierenden Bestand.
- **AC-US03-03:** Gegeben, die Menge ist ungültig; wenn ich speichere; dann bleibt der Bestand unverändert und ich sehe einen konkreten Fehler.

## US-04 – Entnahme verbuchen (REQ-04, REQ-05)

**Als** lagerverantwortliche Person **möchte ich** eine Entnahme verbuchen, **damit** der verfügbare Bestand die tatsächliche Lagerentnahme widerspiegelt.

- **AC-US04-01:** Gegeben, die Entnahmemenge ist positiv und nicht größer als der Bestand; wenn ich speichere; dann sinkt der Bestand genau um diese Menge und die Bewegung erscheint in der Historie.
- **AC-US04-02:** Gegeben, die Entnahmemenge ist größer als der Bestand; wenn ich speichere; dann wird sie abgewiesen, der Bestand bleibt unverändert und der verfügbare Bestand wird angezeigt.
- **AC-US04-03:** Gegeben, die Menge ist null, negativ oder keine ganze Zahl; wenn ich speichere; dann wird die Entnahme abgewiesen und Bestand sowie Historie bleiben unverändert.

## US-05 – Knapp werdende Produkte erkennen (REQ-06)

**Als** lagerverantwortliche Person **möchte ich** Produkte am oder unter ihrem Mindestbestand sehen, **damit** ich eine Nachbestellung rechtzeitig prüfen kann.

- **AC-US05-01:** Gegeben, ein aktives Produkt hat Bestand kleiner oder gleich seinem Mindestbestand; wenn ich die Niedrigbestandsübersicht öffne; dann wird es dort angezeigt.
- **AC-US05-02:** Gegeben, ein aktives Produkt hat Bestand über seinem Mindestbestand; wenn ich die Niedrigbestandsübersicht öffne; dann wird es dort nicht angezeigt.
- **AC-US05-03:** Gegeben, eine erfolgreiche Lagerbewegung ändert die Bestandsgrenze; wenn ich die Übersicht erneut ansehe; dann entspricht sie dem aktualisierten Bestand.

## US-06 – Nicht mehr verwendete Produkte archivieren (REQ-07, Could)

**Als** lagerverantwortliche Person **möchte ich** nicht mehr verwendete Produkte archivieren, **damit** die aktive Liste übersichtlich bleibt, ohne die Bewegungshistorie zu verlieren.

- **AC-US06-01:** Gegeben, ein Produkt wird archiviert; wenn ich die aktive Produktliste öffne; dann erscheint es dort standardmäßig nicht mehr.
- **AC-US06-02:** Gegeben, ein Produkt ist archiviert; wenn ich seine Historie öffne; dann sind die zuvor gespeicherten Bewegungen weiterhin lesbar.
- **AC-US06-03:** Gegeben, eine Artikelnummer gehört zu einem archivierten Produkt; wenn ich sie einem neuen Produkt zuweisen möchte; dann wird die doppelte Artikelnummer abgewiesen.

## US-07 – Inventur durchführen (REQ-08)

**Als** lagerverantwortliche Person **möchte ich** den gezählten Bestand eines Produkts abgleichen, **damit** die Anwendung reale Abweichungen korrekt und nachvollziehbar übernimmt.

- **AC-US07-01:** Gegeben, der gezählte Bestand weicht vom gespeicherten Bestand ab; wenn ich die Inventur speichere; dann entspricht der neue Bestand der Zählung und die Differenz erscheint als Inventurkorrektur in der Historie.
- **AC-US07-02:** Gegeben, der gezählte Bestand stimmt bereits überein; wenn ich die Inventur abschließe; dann bleibt die Historie unverändert und die Übereinstimmung wird bestätigt.
- **AC-US07-03:** Gegeben, ich gebe einen negativen Bestand ein oder das Produkt ist archiviert; wenn ich die Inventur speichere; dann wird sie abgewiesen und Bestand sowie Historie bleiben unverändert.
## US-08 – Lagerdaten sichern und weiterverwenden (REQ-09)

**Als** lagerverantwortliche Person **möchte ich** Produktbestände und die Bewegungshistorie als CSV herunterladen, **damit** ich die Daten sichern oder in einer Tabellenkalkulation weiterverwenden kann.

- **AC-US08-01:** Gegeben, aktive und archivierte Produkte sind vorhanden; wenn ich den Bestands-Export herunterlade; dann enthält die Datei alle Produkte samt Status und Bestandswerten.
- **AC-US08-02:** Gegeben, Bewegungen sind für aktive und archivierte Produkte vorhanden; wenn ich den Historien-Export herunterlade; dann enthält die Datei alle Bewegungen mit Richtung, Zeit und Bestand danach.
- **AC-US08-03:** Gegeben, ich exportiere Daten; dann bleiben Produktbestand und Historie unverändert und die Datei lässt sich in einer Tabellenkalkulation öffnen.
