# ADR-03: Einzelnes Lager und keine externen Integrationen im MVP

- **Status:** Akzeptiert
- **Datum:** 2026-11-02
- **Bezieht sich auf:** REQ-01 bis REQ-08, NFR-03, NFR-05

## Kontext

Mehrere Lager, Lieferanten, Bestellungen und externe Systeme würden zusätzliche Identitäten, Berechtigungen, Synchronisation und Konfliktregeln erfordern. Die Projektaufgabe verlangt einen vollständigen, aber kleinen Software-Lebenszyklus und keinen umfangreichen ERP-Ersatz.

## Entscheidung

Der MVP verwaltet ein Lager ohne externe Systemintegration. Produktpflege, Bewegungen, Inventurabgleich, Historie und Niedrigbestandsanzeige werden innerhalb derselben Anwendung ausgeführt. Lieferanten, Bestellprozess, Barcode-Scanner, Zahlungen und Buchhaltungsschnittstellen bleiben außerhalb des MVP.

## Betrachtete Alternativen

- **Mehrere Lager mit Umlagerungen:** Realistischer für größere Betriebe, aber verlangt zusätzliche Lagerorte, Umlagerungsstatus und standortbezogene Bestandsregeln.
- **Lieferanten- und Bestellprozess:** Bietet realen Geschäftsnutzen, erweitert aber das Datenmodell und den Workflow deutlich.
- **Integrationen von Beginn an:** Könnten Datenflüsse automatisieren, benötigen jedoch externe Konten, APIs und zusätzliche Fehlerbehandlung.

## Konsequenzen

- **Positiv:** Datenmodell und Use Cases bleiben überschaubar; Anforderungen lassen sich Ende-zu-Ende verfolgen und testen.
- **Negativ:** Der MVP bildet nicht alle Abläufe einer realen Warenwirtschaft ab; spätere Erweiterungen können eine Überarbeitung des Modells erfordern.
- **Erweiterungspfad:** Weitere Lager oder Lieferanten können als neue Anforderungen mit eigener Impact-Analyse aufgenommen werden.

