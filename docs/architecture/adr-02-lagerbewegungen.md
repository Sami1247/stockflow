# ADR-02: Bestandsänderungen als Lagerbewegungen modellieren

- **Status:** Akzeptiert
- **Datum:** 2026-11-02
- **Bezieht sich auf:** REQ-03, REQ-04, REQ-05, NFR-02, NFR-03

## Kontext

StockFlow muss Zugänge und Entnahmen nachvollziehbar speichern. Eine direkte Überschreibung des Produktbestands würde frühere Änderungen und ihre Ursachen verbergen. Zugleich darf ein Fehler keinen teilweise aktualisierten Zustand hinterlassen.

## Entscheidung

Jede erfolgreiche Änderung wird als `StockMovement` mit Produkt, Typ, positiver Menge, Zeitpunkt, optionaler Notiz und resultierender Bestandsmenge gespeichert. Das Produkt hält zusätzlich die aktuelle Bestandsmenge für schnelle Listen- und Niedrigbestandsabfragen. Eine Entnahme wird nur akzeptiert, wenn der resultierende Bestand nicht negativ ist. Bewegung und aktuelle Bestandsmenge werden innerhalb derselben Transaktion gespeichert. Die Bewegungshistorie bleibt die nachvollziehbare Änderungsspur; die aktuelle Menge ist eine transaktional gepflegte Projektion.

## Betrachtete Alternativen

- **Bestand direkt überschreiben:** Einfachere Abfrage des aktuellen Werts, aber keine vollständige Erklärung der Änderungen.
- **Nur Bewegungshistorie, Bestand immer daraus berechnen:** Keine doppelte veränderbare Bestandsquelle, aber jede Liste und Niedrigbestandsabfrage müsste Bewegungen aggregieren.
- **Bewegungshistorie plus gespeicherte aktuelle Menge (gewählt):** Schnelle Leseabfragen, aber beide Werte müssen transaktional konsistent gehalten werden.

## Konsequenzen

- **Positiv:** Bestandsänderungen sind nachvollziehbar; Listen können die gespeicherte aktuelle Menge verwenden; spätere Korrekturabläufe sind denkbar.
- **Negativ:** Es gibt zwei zusammengehörige Datenwerte; die Anwendung muss sie transaktional konsistent halten.
- **Prüfung:** Die Umsetzung muss bei erfolgreicher Buchung beide Werte aktualisieren und bei jeder Ablehnung beide unverändert lassen.
