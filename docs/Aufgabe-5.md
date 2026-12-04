## Aufgabe 5 - Glass-Box-Test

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