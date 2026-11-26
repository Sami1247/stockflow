# StockFlow – Produktvision

> Projektvision für den MVP; betriebliche Abläufe beruhen mangels realem Auftraggeber auf dokumentierten Annahmen.

## Problem

Kleine Betriebe erfassen ihren Bestand oft in Tabellen oder auf Papier. Dadurch ist nicht immer klar, wie viele Artikel aktuell verfügbar sind, wann Ware hinzugekommen oder entnommen worden ist und welche Artikel bald nachbestellt werden sollten.

## Zielgruppe

StockFlow richtet sich an einen kleinen Betrieb mit einem Lager und wenigen Mitarbeitenden, zum Beispiel eine Werkstatt oder einen kleinen Einzelhändler. Die wichtigste Nutzerrolle ist die Person, die den Bestand pflegt.

## Nutzen

StockFlow zeigt den aktuellen Bestand übersichtlich an und hält jede Bestandsänderung als nachvollziehbare Lagerbewegung fest. Ein neu angelegtes Produkt startet mit Bestand null; vorhandene Anfangsbestände werden als Zugang erfasst. Ein Mindestbestand hilft, knappe Artikel früh zu erkennen. Die Anwendung ersetzt im MVP keine Warenwirtschaft und führt keine Bestellungen bei Lieferanten aus.

## Produktziel

Eine Mitarbeitende kann Produkte verwalten, Zugänge und Entnahmen erfassen, den Bestand prüfen und Artikel unterhalb ihres Mindestbestands erkennen. Der Bestand darf durch eine Entnahme nie negativ werden.

## MVP-Grenze

Enthalten sind ein Lager, eine Produktliste, positive Zugänge und Entnahmen, eine Bewegungshistorie und eine Mindestbestandsanzeige. Nicht Teil des MVP sind Benutzerkonten und Rollenrechte, mehrere Lager, Lieferanten- und Bestellverwaltung, Barcode-Scanner, Zahlungsabwicklung sowie externe Integrationen.

## Erfolgskriterien

- Für jedes aktive Produkt lässt sich der Bestand aus seinen erfassten Bewegungen nachvollziehen.
- Eine unzulässige Entnahme kann den Bestand nicht unter null setzen.
- Produkte am oder unter dem Mindestbestand sind in einer eigenen Ansicht erkennbar.
- Die zentralen Bestandsregeln sind durch automatisierte Tests abgedeckt.
