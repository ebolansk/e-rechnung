# E-Rechnung-Tool

<img src="docs/images/logo.png" alt="Logo" width="96">

Sie schreiben Ihre Rechnungen wie gewohnt und speichern sie als PDF. Das Tool macht daraus eine **E-Rechnung** (XRechnung oder ZUGFeRD), prüft deren Format und legt alles geordnet im Archiv ab.

> **Bitte beachten:** Das Tool ist eine Machbarkeitsstudie, also eine frühe Version und kein fertiges Produkt. Nutzen Sie es nur, wenn Sie jedes Ergebnis selbst kontrollieren; für den steuerlich relevanten Echtbetrieb ist es nicht freigegeben.
>
> Das Tool **schlägt** die Angaben aus Ihrem PDF nur vor, Sie bestätigen sie. Die Prüfung sagt, ob das Format stimmt, nicht ob der Inhalt richtig ist. Dafür ist verantwortlich, wer die Rechnung ausstellt. Fragen zu Fristen und Aufbewahrung klären Sie mit Ihrer Steuerberatung.

## So funktioniert es

**1. PDF ins Fenster ziehen.** Auch mehrere auf einmal.

![Übersicht mit mehreren Beispielrechnungen](docs/images/uebersicht.png)

**2. Angaben prüfen.** Links sehen Sie Ihre Rechnung, rechts die ausgelesenen Angaben zum Korrigieren.

![Prüfmaske mit einer erfundenen Beispielrechnung](docs/images/pruefmaske.png)

**3. Ins Archiv übernehmen.** Dort finden Sie jede Rechnung wieder.

![Archiv mit mehreren Rechnungen](docs/images/archiv.png)

## Installieren und starten

Für Windows. Sie brauchen keine Administratorrechte, es wird nichts installiert.

1. Klicken Sie die heruntergeladene ZIP-Datei mit der rechten Maustaste an, wählen Sie **Eigenschaften**, setzen Sie den Haken bei **„Zulassen“** und bestätigen Sie mit OK.
2. Entpacken Sie die ZIP-Datei, zum Beispiel auf den Desktop.
3. Doppelklicken Sie auf `start.cmd`.

**Windows warnt „Herausgeber konnte nicht verifiziert werden“?** Das ist kein Virenfund. Das Programm ist noch nicht digital signiert. Mit Schritt 1 erscheint die Warnung in der Regel nicht. Falls Ihr Firmenrechner den Start verhindert, fragen Sie Ihre IT.

## Die erste Rechnung

1. **PDF ins Fenster ziehen** oder auf „Dateien auswählen…“ klicken.
2. **Beim ersten Mal:** Das Tool fragt nach den Daten des Rechnungsausstellers (also Ihrer Firma). Prüfen, ergänzen, „Anlegen“. Das merkt es sich.
3. **Prüfen:** Gehen Sie die Reiter „Beleg“, „Verkäufer“, „Käufer“ und „Positionen“ durch. Unten steht immer, was noch fehlt. Erst wenn alles geklärt ist, lässt sich die E-Rechnung erzeugen. Weichen die Summen von denen im PDF ab, müssen Sie das ausdrücklich bestätigen.
4. **Ansehen:** Doppelklick auf die Zeile zeigt die fertige E-Rechnung.
5. **„Ins Archiv übernehmen“**, wenn alles passt. Vorher ist nichts gespeichert: Beim Beenden gehen nicht übernommene E-Rechnungen verloren (das Tool fragt nach).

Tipp: Im PDF zoomen Sie mit dem Mausrad und verschieben den Ausschnitt mit gedrückter Maustaste.

## Kunden merken

Die E-Mail-Adresse des Kunden ist in der E-Rechnung Pflicht, steht aber oft nicht auf der Rechnung. Setzen Sie im Reiter „Käufer“ den Haken **„Kunde speichern“**, dann ergänzt das Tool die Angaben beim nächsten Mal selbst.

- Wiedererkannt wird ein Kunde an der Kundennummer, der USt-IdNr. oder an Name und Postleitzahl.
- Ergänzt werden nur leere Felder; sie sind blau hinterlegt.
- Steht auf der Rechnung etwas anderes als gespeichert, zeigt das Tool beides an. Sie entscheiden.
- Eine Kundennummer wird mit in die E-Rechnung geschrieben.
- Ändern und löschen: Menü „Mandanten“, Firma auswählen, „Kunden…“.

## Ihr Archiv

Zu jeder Rechnung gibt es einen Ordner, sortiert nach Firma, Jahr und Monat:

```
Muster GmbH / 2027 / 01 / RE-2027-0001 /
    Rechnung März.pdf               Ihr Original, mit seinem Namen
    Rechnung März_xrechnung.xml     die E-Rechnung (oder Rechnung März_zugferd.pdf)
    pruefprotokoll.html             Ergebnis der Prüfung
    daten.json                      die bestätigten Angaben
```

Über den Menüpunkt **Archiv** suchen Sie nach Rechnungsnummer, Kunde, Ort, Datum oder Betrag. Das Tool überschreibt und löscht dort nichts. Wird eine Datei nachträglich von außen verändert, meldet es das beim nächsten Start. Verhindern kann es Änderungen nicht. Als Aufbewahrungsfrist vermerkt es 8 Jahre ab Ende des Ausstellungsjahres.

## Einstellungen

- **XRechnung oder ZUGFeRD:** XRechnung ist eine reine Datendatei (typisch für Behörden). ZUGFeRD ist ein normales PDF, in dem die Daten zusätzlich stecken.
- **Archivordner** und Ordneraufbau lassen sich ändern. Platzhalter: `{Mandant}`, `{Jahr}`, `{Monat}`, `{Rechnungsnummer}`.
- **Mandanten** sind die Firmen, für die Sie Rechnungen ausstellen. Die XRechnung verlangt zusätzlich Ansprechpartner, Telefon und die Käuferreferenz (bei Behörden: Leitweg-ID).
- **KI-Hilfe** (standardmäßig aus): Sie kann Angaben vorschlagen. Dabei wird der Rechnungstext an den von Ihnen eingerichteten KI-Dienst gesendet, erst nach Ihrer Bestätigung.

## Wenn etwas nicht klappt

- **ZUGFeRD wird abgelehnt:** Im PDF sind die Schriften nicht eingebettet. Speichern Sie das PDF mit eingebetteten Schriften (oft Option „PDF/A“) oder wählen Sie XRechnung.
- **Angaben werden falsch oder gar nicht ausgelesen:** Bei ungewöhnlichen Layouts müssen Sie mehr von Hand korrigieren.
- **Fehler oder Idee?** Siehe „Mitwirken und Sicherheit“ unten.

## Für IT und Technik

- **Gespeichert** wird lokal: im Archivordner (Standard: `archiv/` neben `start.cmd`) und in `daten/` (Einstellungen, Mandanten, Kunden, Protokoll).
- **Updates** (Hilfe → Nach Updates suchen, auf Wunsch beim Start) kommen aus den GitHub-Releases und werden nur mit gültiger Prüfsumme und Ed25519-Signatur installiert. Neue Versionen liegen unter `versionen/`, die bisherige bleibt erhalten und wird automatisch wieder aktiv, wenn die neue nicht startet. Der Programmordner muss beschreibbar sein; bei AppLocker `versionen/` freigeben oder keine Updates nutzen. Einstellungen für Forks: `daten/update.json` (`repo`, `token`, `signingKey`).
- **Nachweisbarkeit:** SHA-256-Hashes in `daten.json` und eine Hash-Kette in `daten/protokoll.jsonl`; kein Dateischreibschutz.
- **Format:** ZUGFeRD im Profil EN 16931 (PDF/A-3), XRechnung als XML. Die KI-Hilfe spricht die Claude API oder OpenAI-kompatible Endpunkte; der Key bleibt standardmäßig nur im Arbeitsspeicher.
- **Selbst bauen:** siehe „Entwicklung“.

## Lizenz und Haftung

Copyright 2026 E-Rechnung-Tool contributors. Das Projekt steht unter der [Apache License 2.0](LICENSE); Hinweise zu Drittkomponenten stehen in [NOTICE](NOTICE). Die Software wird **ohne Gewährleistung und ohne Haftung** bereitgestellt, soweit gesetzlich zulässig (Abschnitte 7 und 8 der Lizenz). Beim ersten Start muss ein Nutzungs- und Haftungshinweis bestätigt werden (Bestätigung in `daten/hinweis.json` und im Protokoll; später unter Hilfe → Nutzungs- und Haftungshinweis). Die inhaltliche Verantwortung für Rechnungen liegt beim Rechnungsaussteller.

## Unterstützung

Das Tool ist kostenlos und Open Source. Wer das Projekt freiwillig unterstützen möchte, kann dem Entwickler [einen Kaffee spendieren](https://buymeacoffee.com/ebolansk) (auch im Programm unter Hilfe → Projekt unterstützen). Das ist freiwillig und begründet keinen Anspruch auf Leistung, Support oder bestimmte Funktionen.

## Mitwirken und Sicherheit

Fehler, Ideen und Pull Requests sind willkommen: siehe [CONTRIBUTING.md](CONTRIBUTING.md) und den [Verhaltenskodex](CODE_OF_CONDUCT.md). Sicherheitslücken bitte vertraulich melden ([SECURITY.md](SECURITY.md)). Änderungen pro Version stehen im [CHANGELOG](CHANGELOG.md). Beispielrechnungen (alle erfunden) liegen in [`beispiele/`](beispiele/).

## Entwicklung

```bash
scripts/setup-tools.sh     # lädt JDK 21 und Maven nach .tools/
scripts/test.sh            # alle Tests
scripts/build-dist.sh      # baut dist/E-Rechnung und das ZIP für Windows x64
```

Release: Version in `pom.xml` und `Version.java` erhöhen, `scripts/build-dist.sh`, dann `scripts/release.sh` (fragt vor dem Veröffentlichen nach).
