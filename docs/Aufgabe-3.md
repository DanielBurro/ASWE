## Aufgabe 3 - Defensive Programmierung und Fehlerbehandlung
### Erweitern Sie die Implementierung von RevAger um Elemente der Defensiven Programmierung und Fehlerbehandlung. Im Einzelnen:

---
### (1) Finden Sie die Stellen im Code, in denen Eingaben des Benutzer weiterverarbeitet werden, insbesondere Texteingaben über UI-Textfelder, und versuchen Sie, die Mechanismen der Fehlerbehandlung bei fehlerhaften Eingaben nachzuvollziehen.

> #### Eingaben des Benutzer
>RevAger ist eine Swing-Anwendung. Texteingaben laufen über `JTextField` (einzeilig) und `JTextArea` (mehrzeilig). Sie werden fast immer mit `getText()` ausgelesen und direkt gespeichert. Die wichtigsten Stellen:
>   * Teilnehmer anlegen: [ConfirmAttendeeAction.java](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java)
>   * Produkt angeben: [EditProductDialog.java:455](../src/org/revager/gui/dialogs/EditProductDialog.java#L455)
>   * Sitzung anlegen: [ConfirmMeetingAction.java](../src/org/revager/gui/actions/meeting/ConfirmMeetingAction.java)
>   * Review-Name und -Beschreibung im Hauptfenster: [MainFrame.java:1420](../src/org/revager/gui/MainFrame.java#L1420)
>   * Einladungspfad: [CreateInvitationsWorker.java](../src/org/revager/gui/workers/CreateInvitationsWorker.java)
>   * Aspekte, Befundbeschreibung, Screenshot-Name, PDF-Texte in den Einstellungen

> #### Mechanismen der Fehlerbehandlung bei fehlerhaften Eingaben

>***(1) Pflichtfelder leer*** \
>Das Programm prüft mit text.trim().equals(""), ob das Feld leer ist oder nur Leerzeichen enthält. Wenn das der Fall ist, passieren folgende zwei Aktionen:
> * Im Dialog erscheint ein Hinweis in Orange `(AbstractDialog.setMessage())`
> * Das Feld bekommt einen orangefarbenen Rahmen (`UI.MARKED_BORDER`). 
>
>Der Dialog bleibt offen, und nichts wird gespeichert. Bevor erneut geprüft wird, werden alle Rahmen wieder auf normal gesetzt. Ein Beispiel dafür ist in [ConfirmAttendeeAction.java:78-86](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L78-L86) zu finden.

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
### (2) Ergänzen Sie den Code, so dass möglichst viele Daten, die von einer Klasse an eine andere Klasse weitergegeben werden, zur sicheren Seite hin zusätzlich auf Konsistenz und Sinnhaftigkeit geprüft werden.

>Alle Daten aus der Oberfläche laufen durch die Verwaltungsklassen in src/org/revager/app/, bevor sie gespeichert werden. Die Verwaltungsklassen bilden jetzt eine zweite Schutzschicht hinter den Prüfungen in der Oberfläche.
>| Methode | Prüfung |
>|---|---|
>| [`MeetingManagement.addMeeting()`](../src/org/revager/app/MeetingManagement.java#L151-L206) über [`checkMeeting()`](../src/org/revager/app/MeetingManagement.java#L57-L80) | Sitzung nicht `null`. Datum, Beginn und Ende vorhanden; Ende nicht vor dem Beginn |
>| [`MeetingManagement.editMeeting()`](../src/org/revager/app/MeetingManagement.java#L245-L277) über [`checkMeeting()`](../src/org/revager/app/MeetingManagement.java#L57-L80) | wie oben, außerdem muss die alte Sitzung im Review existieren (vorher gingen die Änderungen sonst still verloren) |
>| [`MeetingManagement.removeMeeting(int)`](../src/org/revager/app/MeetingManagement.java#L220-L243) | Index liegt im gültigen Bereich |
>| [`AttendeeManagement.addAttendee()`](../src/org/revager/app/AttendeeManagement.java#L458-L490) / [`editAttendee()`](../src/org/revager/app/AttendeeManagement.java#L522-L555), beide über [`checkAttendee()`](../src/org/revager/app/AttendeeManagement.java#L93-L128) | Name nicht leer und höchstens 100 Zeichen, Rolle vorhanden, fehlender Kontakt wird zu `""` |
>| [`ProtocolManagement.addAttendee()`](../src/org/revager/app/ProtocolManagement.java#L240-L276), Vorbereitungszeit über [`checkPrepTime()`](../src/org/revager/app/ProtocolManagement.java#L205-L218) | Teilnehmer und Protokoll nicht `null`, der Teilnehmer muss zum Review gehören (sonst zeigt die Referenz im Protokoll ins Leere), Vorbereitungszeit nicht negativ |
>| [`ProtocolManagement.getAttendees()`](../src/org/revager/app/ProtocolManagement.java#L161-L203) | kaputte Teilnehmer-Referenzen aus der Datei werden übersprungen statt `null` in die Liste zu legen |
>| [`FindingManagement.addExtReference(Bild, Name, …)`](../src/org/revager/app/FindingManagement.java#L361-L395) über [`checkFileName()`](../src/org/revager/app/FindingManagement.java#L397-L428) | Dateiname nicht leer, nicht `.` oder `..`, keine Zeichen wie `/ \ : * ? " < > \|` |


---
### (3) Ergänzen und verbessern Sie ggf. die Fehlerbehandlung dazu entsprechend.

>Die Oberfläche fängt die Exceptions aus den Verwaltungsklassen jetzt ab und zeigt verständliche Meldungen an, statt abzustürzen, Fehler zu verschlucken oder trotz Fehler Erfolg zu melden.
>| Methode | Verbesserung |
>|---|---|
>| [`ConfirmAttendeeAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L87-L94) | Länge des Namens wird schon im Dialog geprüft (Meldung und orangefarbener Rahmen), vorher kam erst beim Speichern ein technischer Datenbankfehler |
>| [`ConfirmAttendeeAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L119-L129) | nach einer `DataException` wird abgebrochen und der Dialog bleibt offen (vorher wurde der Teilnehmer trotzdem hinzugefügt) |
>| [`ConfirmAttendeeAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/ConfirmAttendeeAction.java#L140-L170) | wird ein Teilnehmer von `AttendeeManagement` abgelehnt, erscheint die Meldung im Dialog |
>| [`AddAttToProtAction.actionPerformed()`](../src/org/revager/gui/actions/attendee/AddAttToProtAction.java#L67-L90) | gibt es den Teilnehmer schon, erscheint eine Meldung (vorher Absturz mit `NullPointerException`), abgelehnte Daten werden angezeigt |
>| [`CreateInvitationsWorker.doInBackground()`](../src/org/revager/gui/workers/CreateInvitationsWorker.java#L59-L65) | es wird geprüft, ob der eingetippte Ordner existiert, sonst [Meldung und markiertes Feld](../src/org/revager/gui/workers/CreateInvitationsWorker.java#L147-L152) |
>| [`CreateInvitationsWorker.doInBackground()`](../src/org/revager/gui/workers/CreateInvitationsWorker.java#L95-L112) | nach einem Fehler wird abgebrochen (vorher kam trotzdem „erfolgreich erstellt“) |
>| [`FindingPanel.PasteImageFromClipboardWorker`](../src/org/revager/gui/findings_list/FindingPanel.java#L1003-L1040) | Rückgabewert und Exception von `addExtReference()` werden ausgewertet, bei ungültigem Namen erscheint eine Fehlermeldung (vorher passierte einfach nichts) |
>| [`ConfirmMeetingAction.actionPerformed()`](../src/org/revager/gui/actions/meeting/ConfirmMeetingAction.java#L59-L70) | ein unlesbares Datum wird gemeldet, statt es still durch „heute“ zu ersetzen |
>| [`ConfirmMeetingAction.actionPerformed()`](../src/org/revager/gui/actions/meeting/ConfirmMeetingAction.java#L92-L109) | wird eine Sitzung von `MeetingManagement` abgelehnt, erscheint die Meldung im Dialog, der Dialog bleibt offen |
>| [`FindingsListFrame.updateWorker`](../src/org/revager/gui/findings_list/FindingsListFrame.java#L1137-L1148) | der leere `catch`-Block ist ersetzt: `InterruptedException` beendet den Thread sauber, andere Fehler werden geloggt statt verschluckt |
>| [`lang_de.properties`](../src/org/revager/resources/lang/lang_de.properties#L1336-L1346) | deutsche Übersetzungen für alle neuen Meldungen |