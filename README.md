# ABC-Noten-Editor

Ein Noten-Editor für Chorstimmen und Lieder – als **einzelne HTML-Datei** und als **Android-App**. Noten gibt man über eine Klaviatur ein (oder singt sie ins Mikrofon), sieht sofort das Notenbild, kann es abspielen, mit Liedtext versehen, drucken und exportieren. ABC- oder Programmierkenntnisse sind nicht nötig.

Oberfläche in **Deutsch / English / Русский**, hell und dunkel.

## Aufrufen

1. **Online:** https://lanixx-hh.github.io/abcjs-online-editor/
2. **Lokal:** `index.html` herunterladen und im Browser öffnen.
3. **Android-App:** APK aus den [Releases](https://github.com/LANIXX-HH/abcjs-online-editor/releases) installieren (siehe [android/README.md](android/README.md)).

Web-Version und App funktionieren gleich. Die App läuft komplett offline; die Web-Version lädt Notensatz und Klänge aus dem Internet.

**Welche Version läuft?** Im Menü steht neben „Einstellungen“ der Versionsstempel (z. B. `c99a111 · 10.11.2026`). Sieht etwas nach altem Stand aus: Seite neu laden bzw. Tab schließen und neu öffnen.

## Aufbau der Oberfläche

| Bereich | Inhalt |
|---|---|
| **Oben** | ☰ Menü · 🎤 Singen → Noten · **Text** (Liedtext) · **`</>`** ABC-Code · 🌙/☀︎ Hell/Dunkel · ⏮ Von Anfang · ▶︎ Abspielen |
| **Mitte** | Das Notenbild – hier arbeitet man |
| **Rechts** | Klaviatur zum Eingeben, darüber/darunter die Werkzeuge |
| **Menü** | Einstellungen, Stimmen, Export, Vorlagen, gespeicherte Lieder, Sprache |

☰ öffnet das Menü als Seitenleiste – auf Handy und Computer gleich, damit das Notenbild die volle Breite hat.

## Noten eingeben

### Klaviatur
- Volles Klavier (88 Tasten), senkrecht, zum Scrollen. Jede Taste ist beschriftet: Buchstabe und Solfège (z. B. **C Do**).
- **Tonart-Markierung:** Töne der gewählten Tonart haben einen **grauen Punkt**, der Grundton einen größeren **dunkelroten Punkt**. Beim Öffnen steht der Grundton der Stimmlage unten.
- Taste antippen = Note wird eingefügt und erklingt. Auch Töne ohne Punkt sind wählbar.

### Werkzeuge
- **Länge** (gelber Knopf ♩ ▾): Ganze, Halbe, Viertel, Achtel, Sechzehntel – bezogen auf die Einheitslänge (siehe Einstellungen). Ist eine Note ausgewählt, bekommt sie die neue Länge sofort.
- **Zeichen ▾:** neue Zeile, Wiederholung auf `|:`, Wiederholung zu `:|`.
- **Pause**, **Takt |**, **⌫ Löschen** (löscht vor der Einfügemarke).

### Tonart (Quintenzirkel)
Der gelbe Knopf unten zeigt die Tonart, z. B. **C-Dur / Do Major**. Antippen öffnet den Quintenzirkel:
- außen die Vorzeichen als kleines Notensystem, Mitte Dur, innen Moll (jeweils Name und Solfège);
- einmal antippen = Tonart wird unten groß angezeigt (Vorzeichen, Name, Anzahl ♯/♭);
- **Ganzes Stück** (oder die Tonart nochmal antippen) = Tonart des Stücks (`K:` im Kopf). Ges/Fis und es/dis sind geteilte Felder.
- **Ab Takt n** = Tonartwechsel ab dem Takt an der Einfügemarke, in allen Stimmen (`[K:…]` am Taktanfang). Steht dort schon ein Wechsel, wird er ersetzt; wählt man die Tonart, die dort ohnehin gilt, wird der Wechsel entfernt.
- **Nur Takt n** = wie „Ab Takt“, im nächsten Takt gilt wieder die vorherige Tonart.
- Der gelbe Knopf zeigt immer die Tonart **an der Einfügemarke**; Klaviatur-Punkte, Schreibweise neuer Noten, Ziehen und „Nur Töne der Tonart“ beim Singen richten sich danach.

### Noten im Notenbild bearbeiten
- **Note antippen:** wählt sie aus, setzt die Einfügemarke dahinter und spielt sie ab. Neue Noten werden an dieser Stelle eingefügt.
- **Note ziehen** (Tonhöhe ändern): nur wenn unter *Einstellungen → Bearbeiten → Noten ziehen* eingeschaltet. Standardmäßig aus, damit beim Scrollen nichts verrutscht.

### Singen statt tippen
- **🎤** oben antippen und singen oder summen – erkannte Töne werden als Noten in die aktive Stimme geschrieben. Unten erscheint eine Anzeige (Note, Frequenz, Pegel); **Stop** beendet.
- Beim Singen wird nichts abgespielt (sonst hört das Mikrofon den Lautsprecher).
- Einstellungen im Menü unter *Mikrofon* (bleiben gespeichert):
  - **Stimmlage**, **Empfindlichkeit**, Browser-Rauschunterdrückung
  - **Reaktion:** so lange muss ein Ton gleich bleiben, bevor er geschrieben wird (Standard 120 ms; höher = ruhiger)
  - **Glättung:** über wie viele Messungen gemittelt wird (Standard 5)
  - **Nur Töne der Tonart:** gesungene Töne werden auf die Tonleiter der eingestellten Tonart gerundet (Standard an)
  - **Stimmung ausgleichen:** wer insgesamt etwas zu hoch/zu tief singt, wird ausgeglichen; die Abweichung steht in der Anzeige (z. B. `−30 ct`)
- Zwischen zwei Nachbartönen springt die Erkennung nicht hin und her: ein Ton bleibt, bis die Stimme deutlich beim nächsten ist.
- Tipp: Töne klar absetzen, ruhige Umgebung.

## Stimmen

Die Leiste über dem Notenbild zeigt die Stimmen:
- **Stimme antippen** = in diese Stimme eingeben. **Die aktive Stimme (▾) nochmal antippen** = ihr Menü: Name, Notenschlüssel, Instrument, Lautstärke, Mikrofon-Stimmlage; bei der letzten Stimme „Stimme entfernen“.
- **🔈 / 🔇** neben jeder Stimme = Klang an/aus beim Abspielen und im MP3. Die Noten bleiben im Notenbild, im Code und im Druck.
- **＋** = Stimme hinzufügen (bis 4). **⚙** = Bündelung der Systeme (jede einzeln · paarweise 1+2, 3+4 · 1+2 zusammen).
- Entfernte Stimmen behalten ihre Noten, solange das Lied offen ist; mit ＋ kommen sie zurück. Vor dem Speichern wieder hinzufügen, sonst fehlen sie in der Datei.
- Eine Stimme = einstimmig. Die Klaviatur zeigt pro Stimme den passenden Tonumfang.
- **Geteilte Stimmen (divisi):** Stimmen, deren ID sich nur durch eine Zahl unterscheidet (`S`/`S2`, `T`/`T2`, `B`/`B2`, `T1`/`T2`), gehören zu **einer** Stimme der Leiste. Klang an/aus, Instrument und Lautstärke gelten für die ganze Gruppe; eingegeben wird in die erste (`T`), die Teilstimme (`T2`) bearbeitet man im ABC-Code. Das Stimmen-Menü zeigt die Teilstimmen an.

**Takt-Prüfung** (nur im Editor, nie im Druck/Export):
- Über dem Notenbild steht für den Takt an der Einfügemarke die Länge jeder Stimme in Vierteln, z. B. *Takt 7 · Sopran 6 · Alt 6 · Tenor 5½ (−½) · Bass 6*. Die längste Stimme ist der Maßstab; kürzere Stimmen sind rot.
- Gezählt wird, was abcjs zeichnet: Triolen, Punktierungen, Akkorde und Pausen richtig, Vorschlagsnoten zählen nicht. Takte werden pro Stimme von vorn durchgezählt – fehlt einer Stimme ein Taktstrich, weichen ab dort alle folgenden Takte ab.
- Einstimmig: *Takt 7 · 6 Viertel*.

## Liedtext

Knopf **Text** oben öffnet die Liedtext-Ebene (Noten sind dabei gesperrt):
- Unter jedem System ein Feld pro Textzeile. Liegen zwei Stimmen auf einem System, gehört der Text zur oberen.
- **+ Text** fügt eine weitere Zeile (Strophe) hinzu, **×** entfernt sie.
- Unter jedem Feld: *Noten · Silben* – grün, wenn es passt.
- Schreibweise: Silben mit `-` trennen (`Lo-be den Herr-en`), `_` hält eine Silbe über die nächste Note, `*` überspringt eine Note, `|` springt zum nächsten Takt.
- Ganz unten **+ Freitext**: Text, der unter das ganze Stück gedruckt wird.

Erneut **Text** antippen kehrt zur Noteneingabe zurück.

## Abspielen
**▶︎** spielt das Stück – ist vorher eine Note angetippt, ab dieser Note. **⏮** springt an den Anfang und spielt von dort; die gerade klingende Note wird **rot** markiert (bei offenem ABC-Code auch die Stelle im Code). **⏸** pausiert.

## ABC-Code
**`</>`** blendet den ABC-Code über dem Notenbild ein:
- direkt bearbeiten; **Kopieren** kopiert ihn. Änderungen im Code werden automatisch übernommen, sobald man im Noten-Editor weiterarbeitet (Klaviatur, Note antippen/ziehen, Menü). **↻ ABC übernehmen** liest sofort ein.
- **Note und Code verbunden:** Note im Notenbild antippen → sie wird im Code rot markiert. Cursor im Code auf, vor oder direkt hinter eine Note setzen (auch mit den Pfeiltasten) → die Note ist im Notenbild ausgewählt und die Klaviatur schreibt dort weiter.
- Eigener ABC-Code (z. B. aus anderen Programmen) kann hier eingefügt werden. Alles, was der Editor nicht selbst bearbeitet – Liedtext, Bögen, Akkorde, Verzierungen, Kommentare, Halsrichtung usw. –, bleibt unverändert erhalten.
- **📂 Datei öffnen** (nur App): `.abc`-/Textdatei vom Gerät oder aus Google Drive laden. Enthält die Datei mehrere Stücke (`X:`), wählt man eines aus.
- **💾 Speichern** (nur App): ABC-Code als `.abc`-Datei speichern – Ordner, Google Drive und Dateiname wählt man im Android-Dialog (vorgeschlagen: Titel des Lieds).
- Leerzeilen innerhalb eines Stücks werden zu `%` (in ABC beendet eine Leerzeile sonst das Stück).

## Einstellungen (Menü)

| Bereich | Inhalt |
|---|---|
| **Lied-Info** | Titel, Komponist, Taktart, Tempo, Einheitslänge – Taktart/Tempo/Einheitslänge auch „— Keine —“ |
| **Bearbeiten** | Noten ziehen ein/aus |
| **Mikrofon** | Empfindlichkeit, Reaktion, Glättung, nur Töne der Tonart, Stimmung ausgleichen, Rauschunterdrückung |
| **Klang** | Instrument, Lautstärke, Klang an/aus: pro Stimme über die Stimmen-Leiste (siehe *Stimmen*). 12 Instrumente: Klaviere, Glocken, Chor, Kirchenorgel |
| **Darstellung** | **Schrift** für Titel, Liedtext und Texte im Notenbild (Standard, EB Garamond, Lora, Merriweather, Roboto, Lato, Nunito, Dancing Script, Caveat, Kirchenslawisch „Ponomar“) – gilt auch für Druck und ABC-Code, Transponieren – ändert nur die Anzeige und den Druck, nicht die Noten |
| **Export** | siehe unten |
| **Vorlagen** | C-Dur Tonleiter, Hänschen Klein, Walzer, SATB-Beispiel |
| **Gespeicherte Lieder** | eigenes Lied speichern, laden, löschen (im Browser bzw. in der App) |

**Einheitslänge:** Ein Klick schreibt z. B. `C`; wie lang dieses `C` ist, bestimmt die Einheitslänge (1/4 = Viertel, 1/2 = Halbe …). Umstellen ändert die Darstellung aller Noten entsprechend.

Sprache (DE/EN/RU) wird oben im Menü gewählt. Ganz unten im Menü: **📖 Anleitung** (diese Seite – in der App offline eingebaut) und **Projekt auf GitHub**.

## Drucken & Export

| | Web | App |
|---|---|---|
| **PDF-Vorschau / Drucken** | Druckdialog öffnet sich direkt; dort „Als PDF speichern“ wählen | Noten drucken (Android-Druck, auch als PDF) |
| **ABC-Datei** | ✓ | ✓ |
| **MIDI** | – | ✓ |
| **MP3** | – | ✓ |

Gedruckt wird auf A4, Zeilen wie im Editor, Systeme werden nicht über Seitenränder getrennt.

## Technik (kurz)

- Eine HTML-Datei, JavaScript ohne Build-Schritt; Notensatz und Klang mit [abcjs](https://abcjs.net).
- Gespeichert wird lokal (localStorage); Lieder, Sprache, Theme und Einstellungen bleiben auf dem Gerät.

## Veröffentlichung

- **Web:** Jeder Push auf `main` wird per GitHub Actions nach GitHub Pages veröffentlicht (`.github/workflows/pages.yml`, inkl. Versionsstempel).
- **App:** siehe [android/README.md](android/README.md).
