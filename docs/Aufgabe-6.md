## Aufgabe 6 - Zufallsbasierter Test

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