# Kursdaten für die Cores `seiten` und `user`

Die Labs laden ihre Daten nur aus diesem Ordner, es gibt keinen Abruf aus dem Netz während des Kurses.

| Datei | Inhalt | Größe |
|---|---|---|
| `seiten.jsonl` | 666 Wikipedia-Artikel (600 deutsch, 66 englisch), ein Dokument je Zeile | 5.845.027 Bytes |
| `seiten_vektor.jsonl` | dieselben 666 Dokumente mit dem zusätzlichen Feld `vektor` (1.024 Werte je Dokument) | 20.966.442 Bytes |
| `seiten_manifest.json` | Auswahl mit pageid und Revisions-ID je Dokument, Kategorienliste, Abrufzeit | 130.300 Bytes |
| `user.jsonl` | 2.000 synthetische Personen, ein Datensatz je Zeile | 511.625 Bytes |
| `judgements.csv` | bewertete Abfrageliste, **Vorschlag**, Freigabe durch den Trainer | 4.916 Bytes |
| `pdf/` | fünf PDF-Dateien für Solr Cell mit Tika Server | je 4 bis 5 KB |

Alle Textdateien sind UTF-8 ohne ASCII-Escapes, Zeilenende `\n`. `seiten.jsonl` enthält kein Feld `vektor`; die Embeddings stehen in `seiten_vektor.jsonl`.

## Core `seiten`: Herkunft und Lizenz

- **Quelle:** de.wikipedia.org und en.wikipedia.org über die MediaWiki-API. Grundlage ist der Wikitext genau einer Revision je Artikel (`prop=revisions`, `rvprop=content`), den `scripts/fetch_wikipedia.py` in Klartext umwandelt.
- **Abruf:** 16.11.2026, Zeitstempel im Manifest `2026-11-16T22:50:32Z`.
- **Lizenz:** Die Texte stehen unter Creative Commons Namensnennung, Weitergabe unter gleichen Bedingungen 4.0 International (CC BY-SA 4.0), https://creativecommons.org/licenses/by-sa/4.0/deed.de, Rechtstext https://creativecommons.org/licenses/by-sa/4.0/legalcode.de.
- **Namensnennung:** je Dokument über die URL im Feld `url`. Die Autorinnen und Autoren stehen in der Versionsgeschichte des Artikels. Die verwendete Fassung ist über die Revisions-ID im Manifest abrufbar: `https://de.wikipedia.org/w/index.php?oldid=<revid>` (für englische Artikel `en.wikipedia.org`).
- **Änderungen gegenüber dem Original:** Umwandlung in Klartext; Vorlagen, Infoboxen, Tabellen, Bilder, Einzelnachweise und die Abschnitte Literatur, Weblinks, Einzelnachweise, Anmerkungen, Siehe auch, Persönlichkeiten, Galerie (englisch entsprechend) entfernt; Volltext auf höchstens 20.000 Zeichen gekürzt. `seiten.jsonl` und die PDF-Dateien stehen als Bearbeitungen unter derselben Lizenz.

## Felder in `seiten.jsonl`

| Feld | Typ | Beschreibung |
|---|---|---|
| `id` | Text | `de-<pageid>` oder `en-<pageid>` |
| `titel` | Text | Artikeltitel |
| `einleitung` | Text | Absätze vor der ersten Überschrift |
| `text` | Text | Volltext als Klartext, Absätze durch eine Leerzeile getrennt, Überschriften als eigener Absatz; gekürzt an einer Absatzgrenze auf höchstens 20.000 Zeichen |
| `url` | Text | Artikel-URL |
| `kategorien` | Liste | sichtbare Wikipedia-Kategorien aus dem Wikitext, ohne Präfix `Kategorie:`/`Category:`, alphabetisch |
| `kategorie_pfad` | Liste | Pfad-Tokens für hierarchische Facetten aus der eigenen Kategorienliste, z. B. `0/Orte`, `1/Orte/Bodensee` |
| `sprache` | Text | `de` oder `en` |
| `geaendert_am` | Datum | Zeitstempel der verwendeten Revision, ISO 8601 in UTC, z. B. `2026-11-03T03:09:49Z` |
| `laenge` | Zahl | Zeichen des Volltexts vor dem Kürzen |
| `ort` | Text | `lat,lon` mit fünf Nachkommastellen, nur bei Artikeln mit Koordinate |

Die Reihenfolge der Zeilen: erst deutsch, dann englisch, jeweils nach pageid.

## Kennzahlen `seiten`

| Kennzahl | Wert |
|---|---|
| Dokumente | 666 (600 deutsch, 66 englisch) |
| mit Koordinate (`ort`) | 370 (55,6 %), davon 346 deutsch und 24 englisch |
| `laenge` (Zeichen vor dem Kürzen) | Minimum 1.501, unteres Quartil 2.761, Median 4.923, oberes Quartil 10.735, Maximum 118.777 |
| gekürzte Texte | 106 |
| `einleitung` (Zeichen) | Minimum 100, Median 386, Maximum 3.795 |
| Kategorien je Dokument | Median 5 |
| `geaendert_am` | 28.01.2020 bis 16.11.2026 |

Dokumente je Themenfeld (`0/...`), jedes Dokument gehört zu genau einem Themenfeld:

| Themenfeld | deutsch | englisch |
|---|---|---|
| Orte | 200 | 16 |
| Informatik | 140 | 32 |
| Verwaltung | 100 | 8 |
| Hochschulen | 60 | 5 |
| Bauwerke | 50 | 0 |
| Gewässer | 50 | 5 |

Dokumente je Unterkategorie (`1/...`, beide Sprachen; ein Dokument kann in mehreren Unterkategorien eines Themenfelds liegen):

| Unterkategorie | Dokumente | Unterkategorie | Dokumente |
|---|---|---|---|
| Orte/Bodensee | 55 | Informatik/Datenbanken | 54 |
| Orte/Baden-Württemberg | 47 | Informatik/Programmiersprachen | 46 |
| Orte/Bodenseekreis | 44 | Informatik/Suchmaschinen | 43 |
| Orte/Landkreis Konstanz | 42 | Informatik/Information Retrieval | 29 |
| Orte/Kanton Thurgau | 32 | Verwaltung/E-Government | 48 |
| Orte/Landkreis Ravensburg | 21 | Verwaltung/Öffentliche Verwaltung | 43 |
| Orte/Landkreis Lindau | 18 | Verwaltung/Verwaltungsrecht | 25 |
| Hochschulen/Baden-Württemberg | 35 | Gewässer/Seen | 22 |
| Hochschulen/Universitäten | 33 | Gewässer/Flüsse | 20 |
| Bauwerke/Konstanz | 20 | Gewässer/Bodensee | 13 |
| Bauwerke/Kirchen | 18 | Bauwerke/Schlösser | 12 |

## Auswahl der Artikel

Die Kategorienliste steht fest im Skript (`CATEGORIES`) und im Manifest. Je Kategorie liest das Skript die Artikel (ohne Unterkategorien), ordnet sie nach dem SHA-1-Wert von `1:<sprache>:<pageid>` (Seed 1, über das Alphabet gestreut) und übernimmt der Reihe nach Artikel, bis die Obergrenze erreicht ist. Ein Artikel, der schon über eine frühere Kategorie gewählt wurde, zählt nicht erneut.

| Sprache | Kategorie | Pfad | Obergrenze |
|---|---|---|---|
| de | Ort am Bodensee | Orte/Bodensee | 45 |
| de | Ort im Landkreis Konstanz | Orte/Landkreis Konstanz | 35 |
| de | Ort im Bodenseekreis | Orte/Bodenseekreis | 35 |
| de | Ort im Landkreis Ravensburg | Orte/Landkreis Ravensburg | 20 |
| de | Ort im Landkreis Lindau (Bodensee) | Orte/Landkreis Lindau | 15 |
| de | Große Kreisstadt in Baden-Württemberg | Orte/Baden-Württemberg | 35 |
| de | Ort im Kanton Thurgau | Orte/Kanton Thurgau | 15 |
| de | Suchmaschine | Informatik/Suchmaschinen | 30 |
| de | Information Retrieval | Informatik/Information Retrieval | 25 |
| de | Datenbankmanagementsystem | Informatik/Datenbanken | 20 |
| de | Relationales Datenbankmanagementsystem | Informatik/Datenbanken | 12 |
| de | NoSQL | Informatik/Datenbanken | 12 |
| de | Programmiersprache | Informatik/Programmiersprachen | 20 |
| de | Objektorientierte Programmiersprache | Informatik/Programmiersprachen | 12 |
| de | Skriptsprache | Informatik/Programmiersprachen | 9 |
| de | E-Government | Verwaltung/E-Government | 40 |
| de | Öffentliche Verwaltung | Verwaltung/Öffentliche Verwaltung | 35 |
| de | Verwaltungsrecht (Deutschland) | Verwaltung/Verwaltungsrecht | 25 |
| de | Bauwerk in Konstanz | Bauwerke/Konstanz | 20 |
| de | Kirchengebäude im Landkreis Konstanz | Bauwerke/Kirchen | 12 |
| de | Kirchengebäude im Bodenseekreis | Bauwerke/Kirchen | 6 |
| de | Schloss im Bodenseekreis | Bauwerke/Schlösser | 12 |
| de | See in Baden-Württemberg | Gewässer/Seen | 22 |
| de | Fluss in Baden-Württemberg | Gewässer/Flüsse | 20 |
| de | Bodensee | Gewässer/Bodensee | 8 |
| de | Hochschule in Baden-Württemberg | Hochschulen/Baden-Württemberg | 30 |
| de | Universität in Deutschland | Hochschulen/Universitäten | 30 |
| en | Populated places on Lake Constance | Orte/Bodensee | 10 |
| en | Towns in Baden-Württemberg | Orte/Baden-Württemberg | 6 |
| en | Lake Constance | Gewässer/Bodensee | 5 |
| en | Search engine software | Informatik/Suchmaschinen | 8 |
| en | Internet search engines | Informatik/Suchmaschinen | 5 |
| en | Information retrieval | Informatik/Information Retrieval | 4 |
| en | NoSQL | Informatik/Datenbanken | 5 |
| en | Relational database management systems | Informatik/Datenbanken | 5 |
| en | Object-oriented programming languages | Informatik/Programmiersprachen | 5 |
| en | E-government | Verwaltung/E-Government | 8 |
| en | Universities and colleges in Baden-Württemberg | Hochschulen/Baden-Württemberg | 5 |

Alle Obergrenzen wurden erreicht. Beim Erstabruf aussortiert (436 Kandidaten):

| Grund | Anzahl |
|---|---|
| Wikitext kürzer als 3.000 Bytes (meist kleine Weiler und Bäche) | 181 |
| Klartext kürzer als 1.500 Zeichen oder Einleitung kürzer als 100 Zeichen | 131 |
| Weiterleitung (Ortsteile, die in Kategorien stehen, aber auf die Gemeinde verweisen) | 101 |
| Listenartikel (`Liste ...`, `List of ...`, `Comparison of ...`) | 18 |
| bewusst ausgeschlossene Themen: FilesTube, Schattenbibliothek, OceanofPDF (Piraterie), FindFace (Gesichtserkennung), Halalgoogling | 5 |

Personenartikel (Kategorien `Mann`, `Frau`, `Living people`, `... births` und ähnliche) und Begriffsklärungen schließt das Skript ebenfalls aus. Unter den geprüften Kandidaten war beim Abruf vom 16.11.2026 keiner davon.

## Umwandlung und ihre Grenzen

- Vorlagen werden nicht expandiert. Werte, die nur aus Vorlagen kommen, fehlen im Text, vor allem Einwohnerzahlen (`Waiblingen ist eine Mittelstadt mit Einwohnern in Baden-Württemberg`) und Lautschrift (`Konstanz (Aussprache lokal, standarddeutsch, alemannisch und ähnlich)`). Wenige Vorlagen bleiben als Text erhalten, etwa Sprachauszeichnungen, Zitate, Höhenangaben und Einheiten.
- Code- und Formelblöcke (`syntaxhighlight`, `code`, `math`) bleiben mit Zeilenumbrüchen und Einrückung erhalten. Artikel über Programmiersprachen enthalten deshalb Codebeispiele, mathematische Artikel TeX-Ausdrücke.
- Kategorien stammen aus dem Wikitext. Kategorien, die nur Vorlagen setzen (Wartungskategorien), fehlen; das entspricht den sichtbaren Kategorien.
- Die Koordinate ist die primäre Koordinate aus GeoData zum Zeitpunkt des Erstabrufs und steht im Manifest. Sie gehört zur Seite, nicht zur Revision.
- Weil der Wikitext einer Revision unveränderlich ist, ergibt der Wiederaufbau auch später dieselbe Datei, solange die Revisionen nicht gelöscht oder versteckt werden.

## Embeddings (`seiten_vektor.jsonl`)

`scripts/embed_seiten.py` berechnet je Dokument einen Vektor mit dem Mistral-Modell `mistral-embed` (1.024 Dimensionen, Norm 1) und schreibt ihn in das Feld `vektor`. Eingabe je Dokument: Titel, Leerzeile, die ersten 8.000 Zeichen des Felds `text`. Berechnet am 20.11.2026. `scripts/reset.sh 12` lädt diese Datei statt `seiten.jsonl`. Ein neuer Lauf braucht den Schlüssel in `labs/.env`; die Werte können sich dabei in den letzten Stellen unterscheiden. SHA-256 der gelieferten Datei: `b0e027592581479f83d0dc5692191e9c31ad6e8017f6da9b22b7f2363a12ba6d`.

## Core `user`: synthetische Daten

`scripts/make_users.py` erzeugt 2.000 Datensätze mit Seed 1, nur mit der Standardbibliothek. Vor- und Nachnamen stammen aus festen Listen im Skript und werden zufällig kombiniert. Es sind keine realen Personen, alle E-Mail-Adressen liegen unter `example.org`.

| Feld | Typ | Beschreibung |
|---|---|---|
| `id` | Text | `u-0001` bis `u-2000` |
| `vorname` | Text | 83 verschiedene Vornamen, darunter 6 Doppelvornamen (Anna-Lena, Hans-Peter, Karl-Heinz, Marie-Luise, Eva-Maria, Jan-Erik) |
| `nachname` | Text | 192 verschiedene Nachnamen, darunter Doppelnamen |
| `email` | Text | `vorname.nachname@example.org`, Umlaute umschrieben (ä zu ae, ß zu ss), bei Gleichheit mit Zähler (`anna.meier2@...`) |
| `abteilung` | Text | eine von 8 Abteilungen |
| `standort` | Text | eine von 6 Städten |
| `rollen` | Liste | ein bis drei von 6 Rollen |
| `eintritt` | Datum | Eintrittsdatum als vollständiges Solr-Datum in UTC, z. B. `2006-12-12T00:00:00Z`, zwischen 04.01.1995 und 29.10.2026 |
| `aktiv` | Wahrheitswert | 1.810 aktiv, 190 nicht aktiv |
| `sprachen` | Liste | Sprachcodes, immer `de`, dazu zufällig `en`, `fr`, `es`, `it`, `tr`, `pl` |

### Kennzahlen `user`

Bewusst enthaltene Namensgruppen (Vorkommen als Nachname oder als Teil eines Doppelnamens):

| Gruppe | Vorkommen |
|---|---|
| Meier, Maier, Mayer, Meyer | 30, 32, 29, 32 (zusammen 123) |
| Schmidt, Schmitt, Schmid | 29, 26, 36 (zusammen 91) |
| Hofmann, Hoffmann | 30, 35 (zusammen 65) |
| Müller, Schäfer, Größmann | 29, 31, 33 (zusammen 93) |
| Sortierung mit und ohne deutsche Collation verschieden: Öztürk, Özdemir, Ägidius, Ünal, Zimmermann | 36, 32, 34, 25, 36 (zusammen 163) |
| weitere Namen mit Umlaut oder ß: Böhm, Groß, Jäger, Köhler, Krüger, Löffler, Weiß, Wöhrle | 27, 19, 32, 27, 35, 29, 36, 37 |
| Namen mit Zeichen außerhalb des Deutschen: Yılmaz, Horváth | 25, 25 |

- Doppelnachnamen: 123 Datensätze, Doppelvornamen: 162 Datensätze.
- Nachnamen mit Umlaut oder ß: 459 Datensätze.
- E-Mail-Adressen mit Zähler: 260.
- Standort: Konstanz 712, Stuttgart 404, München 287, Berlin 250, Köln 190, Hamburg 157.
- Abteilung: Entwicklung 592, Vertrieb 387, Support 327, Marketing 180, Personal 167, Finanzen 149, IT-Betrieb 106, Einkauf 92.
- Rollen (Mehrfachnennung): Leser 1.403, Autor 844, Redaktion 456, Freigabe 243, Administration 139, Teamleitung 128.
- Sprachen (Mehrfachnennung): de 2.000, en 1.503, fr 330, es 162, tr 135, it 121, pl 82.

## PDF-Dateien

`scripts/make_pdfs.py` erzeugt aus `seiten.jsonl` fünf PDF-Dateien mit reportlab (Schrift Helvetica, A4). Jede Datei enthält den Titel, eine Quellenzeile mit URL, Revisionsstand und Lizenz, dann die Einleitung, bei kurzer Einleitung ergänzt um die folgenden Absätze bis etwa 2.500 Zeichen. Titel, Autor (Wikipedia-Autorinnen und -Autoren) und Betreff mit URL stehen auch in den PDF-Metadaten, die Tika ausliest.

| Datei | Artikel | Dokument | Seiten |
|---|---|---|---|
| `pdf/imperia.pdf` | Imperia (Statue) | `de-150216` | 1 |
| `pdf/bodenseefelchen.pdf` | Bodenseefelchen | `de-867240` | 2 |
| `pdf/konzilgebaeude.pdf` | Konzilgebäude Konstanz | `de-135882` | 2 |
| `pdf/stoppwort.pdf` | Stoppwort | `de-90476` | 2 |
| `pdf/gever.pdf` | GEVER | `de-7707927` | 2 |

## Bewertete Abfrageliste (Vorschlag)

`judgements.csv` ist ein **Vorschlag**, den der Trainer vor dem Kurs freigibt. Spalten: `abfrage`, `doc_id`, `relevanz` (3 sehr relevant, 2 relevant, 1 am Rand relevant), `begruendung`. Nicht aufgeführte Dokumente gelten als nicht relevant.

15 Abfragen mit je 3 bis 6 bewerteten Dokumenten (69 Zeilen). Sie sind so gewählt, dass eine naive Suche nur im Feld `text` ohne Gewichte nicht alles richtig sortiert:

- **Titeltreffer gegen Erwähnung im Fließtext:** `Konstanz`, `Schloss Tettnang`, `Graphdatenbank Abfragesprache`, `Insel Reichenau`. Viele kurze Artikel erwähnen den Begriff oft, der Artikel mit passendem Titel steht nicht vorn.
- **Wortformen und Komposita:** `Dokumentendatenbank` (im Text nur „dokumentenorientiert“ und „dokumentorientiert“), `Personalausweis` (Plural, Genitiv), `Stoppwörter` (Titel im Singular), `Felchen` (Bodenseefelchen, Blaufelchen, Felchenfangverbot).
- **Mehrdeutige oder umschriebene Begriffe:** `Hochschule am Bodensee` (Universität statt Hochschule), `Open Data` (deutsch „offene Daten“, englische Artikel mit „open“ und „data“ stören), `Suchmaschine für wissenschaftliche Literatur`, `Bürgerbeteiligung im Internet`, `Ähnlichkeit von Dokumenten`, `elektronische Akte`, `Jan Hus` (auch „Johannes Hus“, ein englischer Artikel).

Gegenprobe mit einem einfachen BM25 nur über `text` (Kleinschreibung, keine Stammformen): mittleres nDCG@10 0,67. Bei `Dokumentendatenbank` findet diese Suche nichts (0,00), bei `Open Data` 0,17, bei `Hochschule am Bodensee` 0,34, bei `Konstanz` 0,44. Mit dem Analyzer `text_de` in Solr liegen die Werte anders; die Ausgangswerte misst Lab 6.

## Wiederaufbau

Aus dem Paketordner:

```
python3 scripts/fetch_wikipedia.py rebuild      # seiten.jsonl aus dem Manifest, rund 15 Anfragen
python3 scripts/make_users.py                   # user.jsonl
python scripts/make_pdfs.py                     # pdf/, braucht reportlab (z. B. in einem venv)
```

`fetch_wikipedia.py` braucht Python 3.10 oder neuer und `requests`. Es drosselt die Anfragen, setzt `maxlag=5` und wartet bei HTTP 429 die angegebene Zeit ab. Die Wikimedia-API lässt für einfache Clients derzeit rund zehn Anfragen je Minute zu. Der Wiederaufbau dauert deshalb etwa zwei Minuten, der Erstabruf (`python3 scripts/fetch_wikipedia.py select`, wählt neu aus und überschreibt auch das Manifest) etwa 17 Minuten.

Prüfwerte (SHA-256) vom 16.11.2026; Erstabruf und zwei Wiederaufbauten ergaben dieselbe Datei, zwei Läufe des User-Generators ebenso:

| Datei | SHA-256 |
|---|---|
| `seiten.jsonl` | `56b3dd9ee07f113c9199adffeff71bfb72fbc4182fc16ddeefc5d5e5b9e514f2` |
| `seiten_manifest.json` | `18126e147e3a4df818682765d6d90d7802ecc8a9930f264782057d665423433d` |
| `user.jsonl` | `90f33cc77af4daf4c1d8779131a6c9b491f0a691dec11b97b5b1d5fe192c56a8` |
