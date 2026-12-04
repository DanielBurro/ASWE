## Aufgabe 4 - JUnit-Testfälle
### Erstellen Sie möglichst gute JUnit-Testfälle für RevAger. Überlegen Sie sich, welche Äquivalenzklassen Sie bilden können. Jede Äquivalenzklasse muss durch mindestens einen Testfall abgedeckt sein. Denken Sie daran, auch für die Testfälle Code-Kommentare zu erstellen. Die GUI müssen Sie nicht testen.

> #### Einrichtung
>Im Projekt lag nur JUnit 4.7, in den Folien wird aber JUnit 5 benutzt. Deshalb habe ich die JAR `junit-platform-console-standalone-1.11.4.jar` nach `lib-dev/` heruntergeladen und zusammen mit dem neuen Quellordner `test` in [.classpath](../.classpath#L4) eingetragen. Wegen `*.jar` in `.gitignore` muss sie wie in Aufgabe 2 mit `git add -f` hinzugefügt werden. \
>RevAger speichert seine Datenbank normalerweise im Home-Verzeichnis. Damit die Tests meine echten Daten nicht verändern, stellt [TestHelper.java](../test/org/revager/app/TestHelper.java) vorher einen Ordner im Temp-Verzeichnis ein. Jeder Test ruft im `@BeforeEach` `TestHelper.neuesReview()` auf und startet so mit einem leeren Review.

> #### Vorgehen
>Getestet werden die Verwaltungsklassen in `src/org/revager/app/`, weil dort alle Daten aus der Oberfläche durchlaufen. Für jede Methode habe ich gültige und ungültige Äquivalenzklassen gebildet und aus jeder Klasse einen Repräsentanten getestet. Dazu kommen Grenzwerte und, wegen des Fehlermodells aus den Folien, das erste und letzte Element von Listen. Jede Testklasse hat oben einen Kommentar mit Anfangszustand und Äquivalenzklassen (Kürzel wie `N1`, `U2`), über jedem Test steht, welche Klasse er abdeckt. \
>Beispiel: Prüfling `addAttendee()`, Anfangszustand leeres Review, Eingabe Name mit 101 Zeichen → Soll: `IllegalArgumentException`, weiterhin 0 Teilnehmer.

> #### Äquivalenzklassen
>| Methode | gültig (Repräsentant → Soll) | ungültig (Repräsentant → Soll) |
>|---|---|---|
>| [`addAttendee()`](../test/org/revager/app/AttendeeManagementTest.java) | Name normal, Name mit genau 100 Zeichen, Kontakt `null` → wird `""`, neue Teilnehmer → Ids 1, 2 | Name mit 101 Zeichen, leer, `"   "`, `null`, Rolle `null` → `IllegalArgumentException`; doppelter Teilnehmer → `null` |
>| `removeAttendee()` / `editAttendee()` | ohne Protokoll → entfernt; gültige neue Daten → `true`, Id bleibt | im Protokoll → bleibt; alter Teilnehmer unbekannt → `false`; neuer Name leer → Exception |
>| [`addMeeting()`](../test/org/revager/app/MeetingManagementTest.java) | 10:00–12:00, Ende gleich Beginn → hinzugefügt, nach Datum sortiert | Ende 1 Minute vor Beginn, Datum/Beginn/Ende `null` → `IllegalArgumentException`; Sitzung `null` → `NullPointerException` |
>| `removeMeeting(int)` / `editMeeting()` | Index 0 → entfernt; gültige neue Sitzung → ersetzt | Index -1 und Index = Anzahl → `IndexOutOfBoundsException`; alte Sitzung unbekannt oder neue ungültig → Exception |
>| [`ProtocolManagement.addAttendee()`](../test/org/revager/app/ProtocolManagementTest.java) | Vorbereitungszeit 1 h, 0, `null` → eingetragen; doppelt → nur einmal | negative Zeit, Teilnehmer nicht im Review → `IllegalArgumentException`; `null` → `NullPointerException` |
>| `ProtocolManagement.getAttendees()` | gültige Referenz → in der Liste | Referenz `"abc"` oder `"99"` → übersprungen |
>| [`addFinding()`](../test/org/revager/app/FindingManagementTest.java) | fortlaufende Nummern, auch über Protokolle; Beschreibung mit Text → vollständig | Beschreibung leer / `null` → unvollständig; derselbe Befund zweimal → `null` |
>| Befunde verschieben | erster ganz nach unten → am Ende; erster nach oben / letzter nach unten → bleibt | – |
>| `addExtReference(Bild, Name)` | `"screenshot"` → angehängt | `null`, `""`, `"."`, `".."`, `"../bild"`, `"C:bild"` → `IllegalArgumentException` |
>| [Schweregrade](../test/org/revager/app/SeverityManagementTest.java) | neuer Name → hinten angehängt; Entfernen → Befunde bekommen den Schweregrad davor | vorhandener Name (auch mit Leerzeichen) → keine Änderung; letzter Schweregrad → nicht entfernbar |
>| [Speichern / Laden](../test/org/revager/app/ApplicationControlTest.java) | `.rev`, `.xml` → nach Laden dieselben Daten; ohne Endung → `.rev` angehängt; Beispieldatei `Review Example 1.rev` → geladen | Pfad im Anwendungsordner → `ApplicationException`; fehlerhafte oder fehlende Datei → `ResiIOException` |
>| [`AppTools`](../test/org/revager/tools/AppToolsTest.java) | `cutString`: kürzer als / genau max → unverändert, länger → `"Hall..."`; Zufallstext (1000×) → 1–20 Zeichen, keine Ziffern | – |

> #### Gefundene Fehler
>Beim ersten Durchlauf sind 4 Tests fehlgeschlagen. Drei davon gingen auf zwei echte Fehler zurück:
> * **`pushBottomFinding()`:** In der Bedingung stand `isTopFinding` statt `isBottomFinding`, der erste Befund ließ sich nie nach unten schieben. Behoben in [FindingManagement.java:578](../src/org/revager/app/FindingManagement.java#L578).
> * **`removeMeeting(int)`:** Der Index zählte die unsichtbare Dummy-Sitzung mit. Bei einer Sitzung in der Zukunft wurde mit Index 0 die Dummy-Sitzung gelöscht. Jetzt bezieht sich der Index auf `getMeetings()`. Behoben in [MeetingManagement.java:229](../src/org/revager/app/MeetingManagement.java#L229).
>
>Der vierte Test schlug nur fehl, weil ich zuerst mit `-Djava.awt.headless=true` getestet habe (`AppTools.writeImageToPNG()` braucht ein AWT-`Label`). \
>Nach den Korrekturen laufen alle **72 Tests** durch, in VS Code über das Testing-Panel. Nicht getestet sind die Oberfläche, der PDF-/CSV-Export und die Aspekte.