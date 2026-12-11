# StockFlow – Produktvision

> Projektvision für den MVP; betriebliche Abläufe beruhen mangels realem Auftraggeber auf dokumentierten Annahmen.

## Problem

Kleine Betriebe erfassen ihren Bestand oft in Tabellen oder auf Papier. Dadurch ist nicht immer klar, wie viele Artikel aktuell verfügbar sind, wann Ware hinzugekommen oder entnommen worden ist und welche Artikel bald nachbestellt werden sollten.

## Zielgruppe

StockFlow richtet sich im Projektbeispiel an die fiktive FjordRad Fahrradwerkstatt in Flensburg. Die Werkstatt verwaltet Ersatzteile wie Fahrradschläuche, Bremsbeläge und Ketten in einem Lager. Die wichtigste Nutzerrolle ist die Person, die den Bestand pflegt. FjordRad ist ein plausibles Szenario für die Anforderungen und kein realer Auftraggeber.

## Nutzen

StockFlow zeigt den aktuellen Bestand übersichtlich an und hält jede Bestandsänderung als nachvollziehbare Lagerbewegung fest. Ein neu angelegtes Produkt startet mit Bestand null; vorhandene Anfangsbestände werden als Zugang erfasst. Inventurkorrekturen gleichen den gespeicherten Bestand mit einer tatsächlichen Zählung ab. Ein Mindestbestand hilft, knappe Artikel früh zu erkennen. Die Anwendung ersetzt im MVP keine Warenwirtschaft und führt keine Bestellungen bei Lieferanten aus.

## Produktziel

Eine Mitarbeitende der FjordRad Fahrradwerkstatt kann Ersatzteile verwalten, Zugänge und Entnahmen erfassen, den Bestand sortieren und prüfen, Inventuren nachvollziehbar abgleichen und Artikel unterhalb ihres Mindestbestands erkennen. Der Bestand darf nie negativ werden.

## MVP-Grenze

Enthalten sind ein Lager, eine Produktliste mit Suche und Sortierung, positive Zugänge und Entnahmen, Inventurkorrekturen, eine Bewegungshistorie und eine Mindestbestandsanzeige. Nicht Teil des MVP sind Benutzerkonten und Rollenrechte, mehrere Lager, Lieferanten- und Bestellverwaltung, Barcode-Scanner, Zahlungsabwicklung sowie externe Integrationen.

## Erfolgskriterien

- Für jedes aktive Produkt lässt sich der Bestand aus seinen erfassten Bewegungen nachvollziehen.
- Eine unzulässige Entnahme kann den Bestand nicht unter null setzen.
- Produkte am oder unter dem Mindestbestand sind in einer eigenen Ansicht erkennbar.
- Die zentralen Bestandsregeln sind durch automatisierte Tests abgedeckt.

