## Aufgabe 7 - Metriken

### (1) Erfassen Sie die wesentlichen Metriken Ihrer Implementierung (Lines of Code, Anzahl Pakete, Anzahl Klassen).

>Gemessen habe ich nur den Programmcode in `src/`. Die Tests in `test/` stehen getrennt in der letzten Spalte. Pakete und Dateien habe ich im Terminal mit `find`/`grep` gezählt, die Klassen mit `javap` aus dem kompilierten Bytecode. Dort sieht man auch innere und anonyme Klassen.

> #### Grundmetriken
>| Metrik | `src/` | `test/` |
>|---|---|---|
>| Pakete | 29 | 2 |
>| Java-Dateien | 240 | 9 |
>| Typen auf oberster Ebene | 240 (223 Klassen, davon 10 abstrakt, 5 Enums, 2 Interfaces) | 9 |
>| innere Klassen / Enums | 37 | – |
>| anonyme Klassen | 308 | – |
>| Methoden / Konstruktoren | 1627 / 299 | – |
>| Zeilen gesamt | 54.166 | 1.899 |
>| davon Leerzeilen | 8.836 | 351 |
>| davon Kommentarzeilen | 16.547 | 415 |
>| davon Code (LOC) | **28.783** | **1.133** |

> #### Eigenanteil pro Aufgabe
>Mit `git blame -w` habe ich für jede Codezeile im aktuellen Stand nachgesehen, aus welchem Commit sie stammt. Gezählt sind alle Codezeilen (ohne Leer- und Kommentarzeilen), die ich neu geschrieben oder verändert habe. Die Commits habe ich über die Commit-Messages den Aufgaben zugeordnet. Zeilen, die ich nur neu eingerückt habe, zählen wegen `-w` nicht mit. Wurde eine Zeile in einer späteren Aufgabe noch einmal geändert, zählt sie bei der späteren.
>| Aufgabe | eigene LOC `src/` | eigene LOC `test/` | gesamt |
>|---|---|---|---|
>| 2 | 0 | 0 | 0 |
>| 3 | 161 | 0 | 161 |
>| 4 | 4 | 687 | 691 |
>| 5 | 0 | 301 | 301 |
>| 6 | 10 | 145 | 155 |
>| **Summe** | **175** | **1.133** | **1.308** |
>
>* **Aufgabe 2:** Für die Portierung auf Java 21 musste kein Java-Code geändert werden. Es reichten `build.xml`, `.classpath` und die JAXB-Bibliotheken in `lib/`.
>* **Aufgabe 3:** 92 LOC aus 3-2 (Prüfungen in den `*Management`-Klassen) und 69 LOC aus 3-3 (Fehlerbehandlung in der GUI).
>* **Aufgabe 4:** Die 4 Zeilen in `src/` sind zwei Fehlerkorrekturen in `FindingManagement` und `MeetingManagement`, die durch die Tests aufgefallen sind.
>* **Aufgabe 6:** Die 10 Zeilen in `src/` sind die Performance-Korrektur in `FindingManagement`.

---
### (2) Prüfen Sie, wie Sie weitere Metriken Ihres Projekts mit Ihrer IDE erfassen können, z. B. Kopplung (Coupling), Zusammenhalt (Cohesion), Durchschnittliche Methodengröße, Code-Kommentar-Anteil.

>VS Code und das „Extension Pack for Java“ haben keine eigene Metrik-Ansicht. Ohne Plugin gibt es nur Hinweise, die man von Hand zusammenzählen müsste:
>| Metrik | Möglichkeit in VS Code ohne Plugin |
>|---|---|
>| Kopplung | CodeLens „x references“ über jeder Methode (`java.referencesCodeLens.enabled`), *Call Hierarchy* und *Type Hierarchy* (Rechtsklick). Das zeigt, wer eine Methode benutzt, aber keine Zahl pro Klasse. |
>| Zusammenhalt | nichts |
>| Methodengröße | Ansicht *Outline* listet die Methoden einer Klasse, die Länge muss man selbst ablesen |
>| Kommentar-Anteil | nichts, nur über eigene Skripte im Terminal |
>
>Für echte Werte braucht man also ein Plugin.

---
### (3) Nutzen Sie ggf. weitere Plugins für Ihre IDE (Suchwort-Beispiele: „Metrics Plugin“, „Measurement Plugin“, „Static Code Analyzer“), z. B. CodeMR für Eclipse: https://marketplace.eclipse.org/content/codemr-static-code-analyser

> #### Pluginauswahl
>CodeMR gibt es nur für Eclipse und IntelliJ. Im VS-Code-Marketplace habe ich nach „Java Metrics“, „Code Metrics“ und „Static Code Analyzer“ gesucht. Die meisten Treffer können kein Java oder messen nur Arbeitszeit. Übrig blieben:
>| Plugin | Metriken | Bewertung |
>|---|---|---|
>| **Java Metrics** (Thandag) | LOC mit/ohne Kommentare, Zyklomatische Komplexität, LCOM3, Halstead | nur für Java, zeigt Werte für Projekt, Paket, Klasse und Methode |
>| Code Complexity Metrics (dev-asilva) | nur Cognitive Complexity | eine Zahl pro Methode als CodeLens, keine Übersicht |
>| Nomos: Java | CBO, LCOM4, Instabilität u. a. | erst im November 2026 erschienen, ca. 15 Installationen, braucht einen eigenen Analyse-Server |
>
>Ich habe Java Metrics über die Erweiterungsansicht installiert. Beim ersten Klick auf *Calculate Java Metrics* kam nur die Meldung „Invalid Arguments“. Das Plugin übergibt jede Datei als String an `parser.parse()` von tree-sitter 0.21.1. Dessen Puffer ist standardmäßig 32 KB groß, und bei größeren Dateien bricht der Parser mit genau dieser Meldung ab. In RevAger sind 7 Dateien größer.
>Ich habe deshalb die installierte Erweiterung gepatcht (`~/.vscode/extensions/thandag.java-metrics-1.0.0/out/fileFinder/FileFinder.js`, Zeile 61) und gebe die Puffergröße passend zur Datei mit: `this.parser.parse(content, null, { bufferSize: content.length * 2 + 1 })`.
>
>Ein zweiter Fehler betrifft die Zyklomatische Komplexität: Das Plugin liest dafür den Methodenrumpf und wirft einen `TypeError`, wenn es keinen gibt. Das ist bei abstrakten Methoden der Fall, z. B. in [ResiIO](../src/org/revager/io/ResiIO.java#L36). Deshalb ist die Zyklomatische Komplexität in [.vscode/settings.json](../.vscode/settings.json) über `java-metrics.enabledMetrics` abgeschaltet.

---
### (4) Erstellen Sie einen kurzen Bericht der Metriken zu Ihrem Projekt (Screenshot der Metrik-Bezeichnungen und konkreten Werte reicht aus). Es müssen mindestens 8 verschiedene Metriken dargestellt sein.

> #### Bericht
>| # | Metrik | Wert | Quelle |
>|---|---|---|---|
>| 1 | Anzahl Pakete | 29 | (1) |
>| 2 | Anzahl Klassen (oberste Ebene / mit inneren) | 240 / 277 | (1) |
>| 3 | Anzahl Methoden | 1627 | (1) |
>| 4 | Lines of Code inkl. Kommentare | 46.878 | Java Metrics, Projekt |
>| 5 | Lines of Code ohne Kommentare | 29.916 | Java Metrics, Projekt |
>| 6 | Kommentar-Anteil | 36,2 % | aus 4 und 5 |
>| 7 | Halstead Length | 188.920 | Java Metrics, Projekt |
>| 8 | Halstead Vocabulary Size | 6.476 | Java Metrics, Projekt |
>| 9 | Halstead Volume | 2.391.894,8 | Java Metrics, Projekt |
>| 10 | Halstead Difficulty | 338,6 | Java Metrics, Projekt |
>| 11 | LCOM3 (Zusammenhalt) | 1,006 | Java Metrics, Klasse `FindingManagement` |
>| 12 | Methodengröße (LOC) | 13 | Java Metrics, Methode `addFinding(Finding, Protocol)` |
>
>Das Plugin zählt alle `.java`-Dateien im Workspace, also auch die Tests. Deshalb sind die 29.916 LOC genau die Summe aus (1): 28.783 in `src/` + 1.133 in `test/`.

> #### Projekt (`project-root`)
>![Metriken des ganzen Projekts](img/A7-projekt.png)

> #### Klasse `FindingManagement`
>![Metriken der Klasse FindingManagement](img/A7-klasse.png)
>
>LCOM3 geht von 0 (guter Zusammenhalt) bis 2, ab 0,7 zeigt das Plugin eine Warnung. Der Wert 1,006 entsteht, weil die meisten Methoden keines der 5 Attribute benutzen. Die Klasse ist also eher eine Sammlung von Hilfsmethoden ohne eigenen Zustand.

> #### Methode `addFinding(Finding, Protocol)`
>![Metriken von addFinding](img/A7-methode.png)
