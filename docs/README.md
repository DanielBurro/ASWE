# Advanced SWE Abgabe

## Aufgabe 2 - Programmeinrichtung und Programmverstehen
### Lesen Sie die gesamte Webseite des Legacy-Software-Projekts revager: https://revager-org.github.io/

---
### a) Richten Sie sich ein eigenes Git-Repository ein. Downloaden Sie den Code von revager und fügen Sie ihn Ihrem Repository hinzu. Machen Sie sich mit der Implementierung der Anwendung vertraut und versuchen Sie, sie bottom-up und top-down zu verstehen. Es handelt sich um eine alte Implementierung von 2009.

> #### Repository einrichten
>Ich habe zunächst ein Fork von dem Git-Repository [revagar-org](https://github.com/revager-org/revager) angelegt. Anschließend habe ich es mittels ```git clone [...]``` auf meinen Rechner lokal geklont. Somit ist ein Download des Codes von dem gegebenen Link entfallen.

> #### Top-Down:
>Auf der Website steht, dass Revager Software-Reviews unterstützt. Das Programm hat zwei Modi: einen für den Moderator, der das Review plant, und einen für den Notar, der in der Sitzung mitschreibt. Man kann Teilnehmer, Prüfaspekte und Sitzungen anlegen und die gefundenen Fehler mit einem Schweregrad ins Protokoll eintragen. Am Ende lässt sich alles speichern oder als PDF bzw. CSV exportieren. Im Code lassen sich diese Befunde ziemlich gut wieder erkennen. Das Paket `gui` enthält die Oberfläche, `app` die eigentliche Logik (zum Beispiel FindingManagement für die Befunde), `app/model` die Daten und `io` das Speichern und Laden. Die Fachbegriffe aus der Hilfe gibt es fast eins zu eins als Klassen, zum Beispiel `Review`, `Attendee`, `Meeting`, `Protocol` und `Finding`.

> #### Bottom-Up
>Ich habe mir einzelne Methoden angeschaut, zum Beispiel `addFinding` in `FindingManagement`. Die Methode hängt einen Befund an ein Protokoll, gibt ihm eine Nummer und ruft danach `fireDataChanged()` auf. Ich wusste erst nicht, wofür dieser letzte Aufruf da ist. Dann habe ich gesehen, dass die Datenklasse `ResiData` von `Observable` erbt und die Oberfläche sich dort als Beobachter anmeldet. Jedes Mal, wenn sich Daten ändern, bekommt die GUI also Bescheid und merkt sich, dass es ungespeicherte Änderungen gibt. \
>Beim Speichern war es ähnlich: Von `SaveReviewAction` bin ich über einen Worker zu ApplicationControl.storeReview gekommen, und von dort zu `XMLResiIO`. Dabei habe ich gemerkt, dass ein Review als XML gespeichert wird. Endet der Dateiname auf `.rev`, packt das Programm die XML-Datei und die Anhänge zusammen in ein ZIP. Aus vielen kleinen Stellen ergibt sich so nach und nach das Bild, wie das Programm aufgebaut ist.

---
### b) Richten Sie sich lokal eine IDE Ihrer Wahl ein (z. B. IntelliJ IDEA), portieren Sie den Code auf eine aktuelle Java-Version und compilieren und starten Sie die Anwendung.

>1. Zunächst von Java 1.8 auf 21 akutalisiert werden. Das macht man in für die JRE in [.classpath:4](../.classpath#L4) für Ant in der [build.xml:7-8](../build.xml#L7-8).

>2. In build.xml muss zusätzlich noch ein Fehler behoben werden. [build.xml:32](../build.xml#L32) verweist für die lib.swingx auf ```${dir.lib.dev}/swingx-1.6.1.jar>```, dabei ist ```${dir.lib}/swingx-1.6.1.jar``` richtig.

>3. Nach dem Öffnen in VS Code mit installiertem JDK 21 zeigte das Problems-Panel 259 Fehler, alle in denselben Dateien. Das Projekt verwendet JAXB (javax.xml.bind), um Review-Dateien als XML zu lesen und zu schreiben. JAXB war bis Java 8 Teil des JDK. Mit Java 11 wurde es mittels JEP 320 entfernt. Auf Java 21 fehlen die Klassen deshalb. Das heißt alles, was sie benutzt, lässt sich nicht kompilieren. Die Herausforderung bestand darin herauszufinden, welche Abhängigkeiten nun benötigt werden, um die Pakete wieder hinzuzufügen. JAXB mit dem import javax deutet darauf hin, dass es die Versionen 2.3._ benutzt (also die alte Version). Ist Maven installiert, kann man einen seperater Ordner mit einer simplen pom.xml anlegen, wo nur die jaxb-runtime als Abhängigkeit vorhanden ist. Mit dem Befehl ```mvn dependency:copy-dependencies``` werden alle benötigten Abhängigkeiten automatisch ermittelt. Die jar-Dateien können in den lib-Ordner verschoben werden. Der temporäre Ordner kann danach wieder gelöscht werden.
>```xml
><project xmlns="http://maven.apache.org/POM/4.0.0"
>         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
>         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
>    <modelVersion>4.0.0</modelVersion>
>
>    <groupId>com.example</groupId>
>    <artifactId>jaxb-check</artifactId>
>    <version>1.0-SNAPSHOT</version>
>
>    <dependencies>
>        <dependency>
>            <groupId>org.glassfish.jaxb</groupId>
>            <artifactId>jaxb-runtime</artifactId>
>            <version>2.3.9</version>
>        </dependency>
>    </dependencies>
></project>
>```

>4. Jetzt sind die jars in `lib`. Damit sie gebaut werden, müssen sie in `.classpath` und `build.xml` hinzugefügt werden:
>
>`.classpath`:
>```xml
><classpathentry kind="lib" path="lib/jakarta.xml.bind-api-2.3.3.jar"/>
><classpathentry kind="lib" path="lib/jaxb-runtime-2.3.9.jar"/>
><classpathentry kind="lib" path="lib/txw2-2.3.9.jar"/>
><classpathentry kind="lib" path="lib/istack-commons-runtime-3.0.12.jar"/>
><classpathentry kind="lib" path="lib/jakarta.activation-1.2.2.jar"/>
>```
>
>`build.xml`(im Block `<path id="RevAger.classpath">`:
>```xml
><fileset dir="${dir.lib}" includes="jakarta.*.jar,jaxb-runtime-*.jar,txw2-*.jar,istack-commons-runtime-*.jar" />
>```

>5. In ```.classpath``` steht JavaSE-21, aber VS Code wusste nicht, welches installierte JDK damit gemeint ist. Deshalb hat es mit dem mitgebrachten Java 25 kompiliert, und gestartet wurde die App mit dem installierten Java 21. Java 21 kann Klassen von Java 25 nicht lesen. Daher sollte in .vscode/settings.json festlegt werden, welches JDK zu JavaSE-21 gehört:
>```json
>{
>  "explorer.compactFolders": false,
>  "java.configuration.runtimes": [
>    {
>      "name": "JavaSE-21",
>      "path": "/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home",
>      "default": true
>    }
>  ]
>}
>```

>6. Um die Änderungen wirksam zu machen muss man sie VS Code neu einlesen lassen. ```Cmd+Shift+P -> Java: Clean Java Language Server Workspace -> Restart and delete```.

>7. In ```.gitignore``` steht *.jar. Neue JAR-Dateien werden deshalb von Git nicht erfasst. Die bestehenden JARs sind nur im Repository, weil sie früher erzwungen hinzugefügt wurden. Für die neuen JARs muss man das genauso machen.
>```bash
>git add -f lib/jakarta.xml.bind-api-2.3.3.jar lib/jaxb-runtime-2.3.9.jar lib/txw2-2.3.9.jar lib/istack-commons-runtime-3.0.12.jar lib/jakarta.activation-1.2.2.jar
>```



---
### c) Probieren Sie die Anwendung aus, geben Sie Daten ein, speichern und laden Sie Daten, editieren und exportieren Sie Daten.

>Zuerst habe ich RevAger über [Main.java](../src/org/revager/Main.java) gestartet. Es öffnet sich ein Assistent, in dem ich „Neues Review planen“ gewählt habe. Danach kommt man ins Hauptfenster. Dort habe ich links den Prüfling eingetragen, also das, was geprüft werden soll. Dafür braucht man einen Namen, eine Version und mindestens eine Referenz. Dazu kamen ein Titel und eine kurze Beschreibung für das Review. \
>Als Nächstes habe ich drei Teilnehmer angelegt: einen Moderator, einen Gutachter und einen Autor. Erst danach kann man den Prüfaspekte-Manager sinnvoll benutzen, weil er mindestens einen Gutachter braucht. Dort habe ich ein paar Aspekte aus den Standard-Katalogen ausgewählt und dem Gutachter zugeteilt. \
>Dann habe ich eine Sitzung mit Datum, Uhrzeit und Ort angelegt. Damit der Button „Protokoll zur Sitzung öffnen/erstellen“ aktiv wird, muss man die Sitzung in der Liste erst einmal anklicken. Im Protokoll habe ich ein paar Befunde mit Beschreibung und Gewichtung eingetragen. \
>Anschließend habe ich das Review einmal als .rev gespeichert. Die .rev-Datei ist eine ZIP mit allen Anhängen. Danach habe ich ein neues, leeres Review angelegt und die zzuvor gespeicherte Dateie wieder geöffnet. \
>Zum Schluss habe ich das Protokoll als PDF und die Befunde als CSV exportiert und Einladungen für die Teilnehmer erstellt. In den erzeugten Dateien standen die eingegebenen Daten richtig drin.

## Aufgabe 3 - Defensive Programmierung und Fehlerbehandlung
### Erweitern Sie die Implementierung von RevAger um Elemente der Defensiven Programmierung und Fehlerbehandlung. Im Einzelnen:

---
### Finden Sie die Stellen im Code, in denen Eingaben des Benutzer weiterverarbeitet werden, insbesondere Texteingaben über UI-Textfelder, und versuchen Sie, die Mechanismen der Fehlerbehandlung bei fehlerhaften Eingaben nachzuvollziehen.

> #### Eingaben des Benutzer
>RevAger ist eine Swing-Anwendung. Texteingaben laufen über `JTextField` (einzeilig) und `JTextArea` (mehrzeilig). Sie werden fast immer mit `getText()` ausgelesen und direkt gespeichert. Die wichtigsten Stellen:
>   * Teilnehmer anlegen: [ConfirmAttendeeAction.java](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java)
>   * Produkt angeben: [EditProductDialog.java:455](../src/org/revager/gui/dialogs/EditProductDialog.java#L455)
>   * Sitzung anlegen: [ConfirmMeetingAction.java](../src/org/revager/gui/actions/meeting/ConfirmMeetingAction.java)
>   * Review-Name und -Beschreibung im Hauptfenster: [MainFrame.java:1420](../src/org/revager/gui/MainFrame.java#L1420)
>   * Einladungspfad: [CreateInvitationsWorker.java](../src/org/revager/gui/workers/CreateInvitationsWorker.java)
>   * Aspekte, Befundbeschreibung, Screenshot-Name, PDF-Texte in den Einstellungen

> #### Mechanismen der Fehlerbehandlung bei fehlerhaften Eingaben

>***(1) Pflichtfleder leer*** \
>Das Programm prüft mit text.trim().equals(""), ob das Feld leer ist oder nur Leerzeichen enthält. Wenn das der Fall ist, passieren folgende zwei Aktionen:
> * Im Dialog erscheint ein Hinweis in Orange `(AbstractDialog.setMessage())`
> * Das Feld bekommt einen orangefarbenen Rahmen (`UI.MARKED_BORDER`). 
>
>Der Dialog bleibt offen, und nichts wird gespeichert. Bevor erneut geprüft wird, werden alle Rahmen wieder auf normal gesetzt. Ein Beispiel dafür ist in [ConfirmAttendeeAction.java:77-86](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L77-86) zu finden.

> ***(2) Fehler von vornherein verhindern*** \
>An einigen Stellen kann man gar nichts Falsches eingeben:
> * **Datum**: Das Datumsfeld lässt sich nicht anklicken und beschreiben (`setFocusable(false)`). Das Datum wird nur über einen Kalender (`DatePicker`) ausgewählt.
> * **Uhrzeit und Dauer**: Diese werden über JSpinner mit festem Bereich eingestellt (Stunden 0–23, Minuten 0/15/30/45). Tippt man doch etwas Ungültiges in den Spinner, verwirft Swing es. Bei der Dauer setzt `commitSpinnerValues()` den Wert in diesem Fall auf 0.
> * **Rolle, Empfehlung, Schweregrad**: Auswahl aus einer festen Liste (`JComboBox`).

> **(3) Falsche Werte implizit ersetzen** \
> Manche falschen Werte ersetzt das Programm ohne Rückmeldung:
> * Ein unlesbares Datum wird zu „heute“, im Protokoll zu `null`.
> * Liegt das Ende vor dem Start, wird das Ende auf Start + 2 h gesetzt.
> * Eine leere Kategorie wird zu „(Keine Kategorie)“.
> * Eine Einstellung, die keine Zahl ist, wird durch einen Standardwert ersetzt.

> **(4) Hinweise, die nichts blockieren** \
>Im Hauptfenster und in der Befundliste wird alles gespeichert. Es erscheinen nur Hinweise wie „Produktname fehlt“, dazu ein markiertes Feld oder ein Warnsymbol am Reiter. Es wird verzögert geprüft. Ein `KeyListener` merkt sich den Zeitpunkt des letzten Tastendrucks.

> **(5) Fehler beim Speichern** \
>Schlägt das Speichern fehl, wirft die Derby-Datenbank eine `DataException`. Die Oberfläche fängt sie ab und zeigt ein Fehlerfenster (`JOptionPane`). Überall werden `PreparedStatements` benutzt, SQL-Injection ist also nicht möglich.

---
### Ergänzen Sie den Code, so dass möglichst viele Daten, die von einer Klasse an eine andere Klasse weitergegeben werden, zur sicheren Seite hin zusätzlich auf Konsistenz und Sinnhaftigkeit geprüft werden.

>Alle Daten aus der Oberfläche laufen durch die Verwaltungsklassen in src/org/revager/app/, bevor sie gespeichert werden. Die Verwaltungsklassen bilden jetzt eine zweite Schutzschicht hinter den Prüfungen in der Oberfläche.
>| Methode | Prüfung |
>|---|---|
>| [`MeetingManagement.addMeeting()`](../src/org/revager/app/MeetingManagement.java#L151-206) | Sitzung nicht `null`. Datum, Beginn und Ende vorhanden; Ende **nicht vor** dem Beginn |
>| [`MeetingManagement.editMeeting()`](../src/org/revager/app/MeetingManagement.java#L245-277) | wie oben, außerdem muss die alte Sitzung im Review existieren (vorher gingen die Änderungen sonst still verloren) |
>| [`MeetingManagement.removeMeeting(int)`](../src/org/revager/app/MeetingManagement.java#L220-243) | Index liegt im gültigen Bereich |
>| [`MeetingManagement.editMeeting()`](../src/org/revager/app/MeetingManagement.java#L245-277) | wie oben, außerdem muss die alte Sitzung im Review existieren (vorher gingen die Änderungen sonst still verloren) |
>| [`MeetingManagement.removeMeeting(int)`](../src/org/revager/app/MeetingManagement.java#L220-243) | Index liegt im gültigen Bereich |
>| [`AttendeeManagement.addAttendee()`](../src/org/revager/app/AttendeeManagement.java#L93-128) / [`editAttendee()`](../src/org/revager/app/AttendeeManagement.java#L522-555) | Name nicht leer und höchstens 100 Zeichen, Rolle vorhanden, fehlender Kontakt wird zu `""` |
>| [`ProtocolManagement.addAttendee()`](../src/org/revager/app/ProtocolManagement.java#L240-276) | Teilnehmer und Protokoll nicht `null`, der Teilnehmer muss zum Review gehören (sonst zeigt die Referenz im Protokoll ins Leere), Vorbereitungszeit nicht negativ |
>| [`ProtocolManagement.getAttendees()`](../src/org/revager/app/ProtocolManagement.java#L161-218) | kaputte Teilnehmer-Referenzen aus der Datei werden übersprungen statt `null` in die Liste zu legen |
>| [`FindingManagement.addExtReference(Bild, Name, …)`](../src/org/revager/app/FindingManagement.java#L380-411) | Dateiname nicht leer, nicht `.` oder `..`, keine Zeichen wie `/ \ : * ? " < > \|` |


---
### Ergänzen und verbessern Sie ggf. die Fehlerbehandlung dazu entsprechend.

>Die Oberfläche fängt die Exceptions aus den Verwaltungsklassen jetzt ab und zeigt verständliche Meldungen an, statt abzustürzen, Fehler zu verschlucken oder trotz Fehler Erfolg zu melden.
>| Methode | Verbesserung |
>|---|---|
>| [`ConfirmAttendeeAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L87-94) | Länge des Namens wird schon im Dialog geprüft (Meldung und orangefarbener Rahmen), vorher kam erst beim Speichern ein technischer Datenbankfehler |
>| [`ConfirmAttendeeAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L119-129) | nach einer `DataException` wird abgebrochen und der Dialog bleibt offen (vorher wurde der Teilnehmer trotzdem hinzugefügt) |
>| [`ConfirmAttendeeAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L140-170) | wird ein Teilnehmer von `AttendeeManagement` abgelehnt, erscheint die Meldung im Dialog |
>| [`AddAttToProtAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/AddAttToProtAction.java#L67-90) | gibt es den Teilnehmer schon, erscheint eine Meldung (vorher Absturz mit `NullPointerException`), abgelehnte Daten werden angezeigt |
>| [`CreateInvitationsWorker.doInBackground()`](../src/org/revager/gui/workers/CreateInvitationsWorker.java#L59-65) | es wird geprüft, ob der eingetippte Ordner existiert, sonst [Meldung und markiertes Feld](../src/org/revager/gui/workers/CreateInvitationsWorker.java#L147-152) |
>| [`CreateInvitationsWorker.doInBackground()`](../src/org/revager/gui/workers/CreateInvitationsWorker.java#L95-112) | nach einem Fehler wird abgebrochen (vorher kam trotzdem „erfolgreich erstellt“) |
>| [`FindingPanel.PasteImageFromClipboardWorker`](../src/org/revager/gui/findings_list/FindingPanel.java#L1003-1040) | Rückgabewert und Exception von `addExtReference()` werden ausgewertet, bei ungültigem Namen erscheint eine Fehlermeldung (vorher passierte einfach nichts) |
>| [`ConfirmMeetingAction.actionPerformed()`](../src/org/revager/gui/actions/meeting/ConfirmMeetingAction.java#L59-70) | ein unlesbares Datum wird gemeldet, statt es still durch „heute“ zu ersetzen |
>| [`ConfirmMeetingAction.actionPerformed()`](../src/org/revager/gui/actions/meeting/ConfirmMeetingAction.java#L92-109) | wird eine Sitzung von `MeetingManagement` abgelehnt, erscheint die Meldung im Dialog, der Dialog bleibt offen |
>| [`FindingsListFrame.updateWorker`](../src/org/revager/gui/findings_list/FindingsListFrame.java#L1137-1148) | der leere `catch`-Block ist ersetzt: `InterruptedException` beendet den Thread sauber, andere Fehler werden geloggt statt verschluckt |
>| [`lang_de.properties`](../src/org/revager/resources/lang/lang_de.properties#L1336-1346) | deutsche Übersetzungen für alle neuen Meldungen |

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
> * **`pushBottomFinding()`:** In der Bedingung stand `isTopFinding` statt `isBottomFinding`, der erste Befund ließ sich nie nach unten schieben. Behoben in [FindingManagement.java:559](../src/org/revager/app/FindingManagement.java#L559).
> * **`removeMeeting(int)`:** Der Index zählte die unsichtbare Dummy-Sitzung mit. Bei einer Sitzung in der Zukunft wurde mit Index 0 die Dummy-Sitzung gelöscht. Jetzt bezieht sich der Index auf `getMeetings()`. Behoben in [MeetingManagement.java:229](../src/org/revager/app/MeetingManagement.java#L229).
>
>Der vierte Test schlug nur fehl, weil ich zuerst mit `-Djava.awt.headless=true` getestet habe (`AppTools.writeImageToPNG()` braucht ein AWT-`Label`). \
>Nach den Korrekturen laufen alle **72 Tests** durch, in VS Code über das Testing-Panel. Nicht getestet sind die Oberfläche, der PDF-/CSV-Export und die Aspekte.

## Aufgabe 5 - Glass-Box-Test

---
### (1) Installieren Sie ein Glassbox-Testing-Tool, Sie finden diese auch unter der Bezeichnung „Code Coverage Measurement Tool“. Messen Sie die Anweisungsüberdeckung Ihrer bestehenden JUnit-Testfälle.

> #### Toolauswahl
>EclEmma (nur Eclipse) und die Coverage von IntelliJ fallen weg, weil ich VS Code benutze. Cobertura wird nicht mehr weiterentwickelt und OpenClover verändert den Quellcode beim Kompilieren, dafür müsste der Ant-Build umgebaut werden. Ich habe mich deshalb für **JaCoCo** entschieden:
> * Der „Test Runner for Java“ aus Aufgabe 4 bringt JaCoCo schon mit (`jacocoagent.jar` im Ordner der Erweiterung). Im Testing-Panel gibt es den Button **„Run Tests with Coverage“**, danach sind die Zeilen im Editor grün, gelb oder rot markiert. In VS Code muss also nichts extra installiert werden.
> * JaCoCo misst als Java-Agent direkt im Bytecode. Das Projekt hat kein Maven/Gradle, und so muss am Build nichts geändert werden.
> * Es läuft mit Java 21 und misst Anweisungen (*Instructions*/*Lines*) und Zweige (*Branches*).
> * EclEmma aus den Folien basiert selbst auf JaCoCo.
>
>Das Panel zeigt die Überdeckung aber nur in VS Code an und erzeugt keinen Bericht. Damit man den Bericht auch exportieren kann, habe ich zusätzlich `jacocoagent-0.8.13.jar` und `jacococli-0.8.13.jar` nach `lib-dev/` gelegt (wegen `*.jar` in `.gitignore` mit `git add -f`) und dafür einen Task in [.vscode/tasks.json](../.vscode/tasks.json) angelegt. \
>Gestartet wird er über **Terminal → Run Task… → „Coverage-Bericht“**. Er kompiliert Programm und Tests nach `out/`, lässt alle Tests mit dem JaCoCo-Agenten laufen und erzeugt daraus den HTML-Bericht in `out/coverage/org.revager.app/index.html`. Davon stammen die Screenshots unten.

> #### Messung der bestehenden 72 Tests
>| Bereich | Anweisungen | Zweige |
>|---|---|---|
>| ganzes Programm | 7,3 % | 10,6 % |
>| ohne GUI | 22,4 % | 24,0 % |
>| Paket `org.revager.app` | 56,2 % | 46,8 % |
>
>Die GUI macht 67,5 % des Bytecodes aus und wird nicht getestet, deshalb ist der Gesamtwert so niedrig. Im Paket `app` waren viele kleine Methoden rot (z. B. Kommentare, `clearProtocol()`, `editSeverity()`), und bei getesteten Methoden fehlte oft der zweite Zweig.
>
>![Überdeckung vorher](img/A5-vorher.png)

---
### (2) Fügen Sie Testfälle hinzu, so dass Sie möglichst 100% Anweisungsüberdeckung und 100% Zweigüberdeckung haben.

> #### Vorgehen
>Ich habe mich auf die vier Klassen beschränkt, die den Ablauf einer Sitzung abbilden (Sitzung -> Protokoll -> Befund -> Schweregrad). Für jede rote oder gelbe Zeile im Bericht habe ich einen Testfall geschrieben, der genau diesen Weg durch den Code nimmt, und dann neu gemessen. Die neuen Tests stehen am Ende der Testklassen unter „Ab hier: Testfälle aus Aufgabe 5“. Insgesamt sind es 29 neue Tests. \
>`AttendeeManagement` habe ich nicht auf 100 % gebracht. Dort geht es zur Hälfte um Aspekte (Katalog-Datenbank), außerdem gibt es eine zufallsabhängige Schleife und `catch`-Blöcke für Datenbankfehler.

> #### Ergebnis
>| Klasse | Anweisungen | Zweige | neue Tests |
>|---|---|---|---|
>| [`MeetingManagement`](../test/org/revager/app/MeetingManagementTest.java) | 84,3 % → **100 %** | 73,7 % → **100 %** | 4 |
>| [`ProtocolManagement`](../test/org/revager/app/ProtocolManagementTest.java) | 70,2 % → **100 %** | 61,9 % → **100 %** | 5 |
>| [`FindingManagement`](../test/org/revager/app/FindingManagementTest.java) | 56,7 % → **100 %** | 51,6 % → **100 %** | 12 |
>| [`SeverityManagement`](../test/org/revager/app/SeverityManagementTest.java) | 57,5 % → **100 %** | 48,6 % → **98,6 %** | 8 |
>
>![Überdeckung nachher](img/A5-nachher.png)
>
>Der eine fehlende Zweig in [`SeverityManagement.getReplaceSeverity()`](../src/org/revager/app/SeverityManagement.java#L169) ist nicht erreichbar: Der Fall „Index 0 und nur ein Schweregrad“ wird vorher von `isSeverityRemovable()` aussortiert.

## Aufgabe 6 - Zufallsbasierter Test

---
### (1) Erstellen Sie einen JUnit-Testfall, der 1000 Review-Sitzungen zufallsbasiert in einer Schleife erstellt. Jede Sitzung soll zufällig 5-200 Befunde haben. Auch hier sollen Sie Werte innerhalb sinnvoller Grenzen zufallsbasiert generiert werden.

>In RevAger hängen die Befunde am Protokoll einer Sitzung (`Review → Meeting → Protocol → Finding`). Der Test [ZufallsTest.java](../test/org/revager/app/ZufallsTest.java) legt deshalb in einer Schleife ein Review mit 1000 Sitzungen an, jede mit Protokoll und zufällig 5–200 Befunden. 

> #### Sinnvolle Grenzen
>| Wert | Zufallsbereich |
>|---|---|
>| Datum | ein Tag in 2030 oder 2031 |
>| Beginn / Dauer | 8:00–17:45 Uhr im Viertelstundentakt / 15 min bis 4 h |
>| Ort | einer aus 5 festen Orten |
>| Beschreibung | 3–10 Wörter aus einer Wortliste, nie leer |
>| Schweregrad | einer der Schweregrade des Reviews |
>| Referenzen | 0–3, z. B. `"Datei12.java, Zeile 345"` |
>
>Der Zufallsgenerator bekommt einen Seed, der in jeder Fehlermeldung steht. So kann man einen fehlgeschlagenen Durchlauf mit genau denselben Daten wiederholen.

---
### (2) Prüfen Sie in dem Testfall, ob die Datenstrukturen plausible Größen und plausible Werte haben und fügen Sie auch Performance-Überprüfungen hinzu, z. B. dass der Testfalls nicht länger als 100ms dauern darf.

>Weil man bei Zufallsdaten die Soll-Werte nicht vorher kennt, merkt sich der Test beim Erzeugen, wie viele Befunde jede Sitzung bekommt, und prüft danach Regeln, die immer gelten müssen:
> * **Größen:** 1000 Sitzungen und 1000 Protokolle mit Befunden, `getNumberOfFindings()` gleich der gemerkten Summe, jede Sitzung hat ihre Anzahl (5–200), `getLastId()` gleich der Gesamtzahl.
> * **Werte:** Sitzungen nach Datum sortiert, Jahr 2030/2031, Dauer 15–240 min, bekannter Ort, jede Befundnummer liegt zwischen 1 und der Gesamtzahl und kommt nur einmal vor, jeder Befund ist vollständig, hat einen gültigen Schweregrad und höchstens 3 Referenzen.

> #### Performance
>| Was (mit `assertTimeout`) | Grenze | gemessen |
>|---|---|---|
>| 1000 Sitzungen mit ca. 100.000 Befunden anlegen | 1 s | ca. 150–200 ms |
>| Abfragen über das ganze Review (`getNumberOfFindings()`, `getLastId()`, …) | je 100 ms | zusammen ca. 10 ms |
>| alle Werte prüfen | 100 ms | ca. 45 ms |
>
>100 ms für den ganzen Test wären wegen der schwankenden Laufzeit nicht zuverlässig, deshalb gilt die Grenze für die Abfragen und die Prüfung. Für das Anlegen habe ich ungefähr das Fünffache der gemessenen Zeit genommen.

> #### Gefundener Fehler
>Beim ersten Durchlauf hat das Anlegen ca. 17 s gedauert. In `FindingManagement.addFinding()` wurde für jeden neuen Befund `getLastId()` aufgerufen, das alle Befunde aller Sitzungen durchsucht. In normalen Reviews mit wenigen Befunden fällt das nicht auf. Bei großen Mengen wächst der Aufwand quadratisch. \
>Jetzt merkt sich [FindingManagement](../src/org/revager/app/FindingManagement.java#L60-L66) die letzte Nummer und zählt nur neu, wenn ein anderes Review geladen oder ein Befund [gelöscht](../src/org/revager/app/FindingManagement.java#L200-L204) wurde ([`addFinding()`](../src/org/revager/app/FindingManagement.java#L176-L190)). Danach: ca. 17 s -> 150–200 ms. Gegen den alten Code schlägt der Test mit `execution exceeded timeout of 1000 ms by 17331 ms` fehl.