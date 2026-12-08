# apache-solr

## Lab 4: SolrJ

Das Maven-Projekt für Lab 4 liegt in `labs/java`, die Kursdaten in `data`.

| Modul | Inhalt |
|---|---|
| `setup-check` | prüft, ob Solr über den Tunnel erreichbar ist |
| `solrj-import` | Importprogramm `JsonlImport` (Übung 2: `toSeitenDocument`) |
| `solrj-suche` | `User`, `UserSearch`, `UserCleanup` (Übung 1: `deleteMatching`) |
| `relevanz-messung` | Lab 6: misst nDCG@10 für die bewerteten Abfragen aus `data/judgements.csv` mit den Parametern aus `relevanz-messung/parameter.txt` |

### Holen

```
git clone https://github.com/grigory-consulting/apache-solr.git
```

Ohne Git: auf GitHub **Code → Download ZIP** und entpacken. Die Ordner `labs` und `data` müssen nebeneinander liegen, das Importprogramm sucht `data/` vom Startordner aus nach oben.

### Starten

Voraussetzung: Die Sitzung `ssh kurs` ist offen, sie trägt den Tunnel zu Solr auf `http://localhost:8983`.

Alle Befehle im Terminal von VS Code im Ordner `labs/java`:

```
mvn -q -pl setup-check compile exec:java
mvn -q -pl solrj-import compile exec:java
mvn -q -pl solrj-suche compile exec:java "-Dexec.mainClass=kurs.solr.suche.UserCleanup"
mvn -q -pl solrj-import compile exec:java "-Dexec.args=seiten"
mvn -q -pl relevanz-messung compile exec:java
```

Lab 6: Tragen Sie Ihre eDisMax-Parameter in `labs/java/relevanz-messung/parameter.txt` ein und starten Sie die Messung erneut. Die letzte Zeile der Ausgabe ist das Mittel nDCG@10 über alle Abfragen.

- `compile` gehört immer dazu, sonst startet Maven einen alten Stand Ihrer Klassen.
- In der PowerShell stehen die `-D`-Angaben in Anführungszeichen.
- Selbst geschrieben wird nur an den Stellen `// TODO: Ihre Lösung`.

### Daten

`data/seiten.jsonl` enthält Texte aus der Wikipedia unter CC BY-SA 4.0, Herkunft und Änderungen stehen in `data/README.md`. `data/user.jsonl` enthält 2.000 synthetische Personen. `data/judgements.csv` ist die bewertete Abfrageliste für Lab 6 (Spalten `abfrage`, `doc_id`, `relevanz` 3/2/1, `begruendung`; nicht aufgeführte Dokumente gelten als nicht relevant).
