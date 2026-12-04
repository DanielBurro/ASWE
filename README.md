# Advanced SWE Abgabe

Das ist die Abgabe von Daniel Burrows aus dem Kurs INF24D für den Kurs Advanced SWE.

## Aufgaben
Eine Beschreibung aller Aufgaben ist in [docs/](docs). Dort habe ich für jede Aufgabe eine kurze Übersicht aufbereitet, was ich in dieser Aufgabe gemacht habe.
>| Aufgabe | Thema |
>|---|---|
>| [1](docs/01_SE-Tools.pdf) | Werkzeuge |
>| [2](docs/Aufgabe-2.md) | Programmeinrichtung und Programmverstehen |
>| [3](docs/Aufgabe-3.md) | Defensive Programmierung und Fehlerbehandlung |
>| [4](docs/Aufgabe-4.md) | JUnit-Testfälle |
>| [5](docs/Aufgabe-5.md) | Glass-Box-Test |
>| [6](docs/Aufgabe-6.md) | Zufallsbasierter Test |
>| [7](docs/Aufgabe-7.md) | Metriken |
>
>Wie viele Codezeilen ich pro Aufgabe selbst geschrieben oder geändert habe, steht in [Aufgabe 7 (1)](docs/Aufgabe-7.md) unter „Eigenanteil pro Aufgabe“.

## Projekt starten
>#### Voraussetzungen
>* JDK 21 (ich habe Eclipse Temurin 21 benutzt). Der Pfad zum JDK steht in [.vscode/settings.json](.vscode/settings.json) und muss ggf. angepasst werden.
>* VS Code mit dem „Extension Pack for Java“ (enthält auch den „Test Runner for Java“)
>#### Tests ausführen
>Im Testing-Panel (Reagenzglas-Symbol links) auf **Run Tests** klicken. Es laufen 102 Tests aus `test/`.
>#### Coverage-Bericht erzeugen
>**Terminal → Run Task… → „Coverage-Bericht“**. Der Task kompiliert alles nach `out/`, führt die Tests mit JaCoCo aus und schreibt den Bericht nach `out/coverage/org.revager.app/index.html`.

## Hinweis zur KI-Nutzung
Ich habe während der Bearbeitung der Aufgaben Claude von Anthropic und Gemini von Google (in Form des KI-Modus in der Google-Suche) als Hilfsmittel genutzt. Die folgende Tabelle erläutert die Nutzung im Detail.

>| Aufgabe | KI-Modell | Verwendungszweck |
>| --- | --- | --- |
>| 1 | – | - |
>| 2 | Claude | Erklärung, warum `jaxb-runtime` 2.3.9 gebraucht wird (b) (ich habe es zuerst mit der akutellsten Version probiert) |
>| 3 | - | - |
>| 4 | - | - |
>| 5 | Claude | Befehl und VS-Code-Task für den Coverage-Bericht erstellt (zuvor habe ich es im Terminal mit einem Befehl aus einer Google-Suche gemacht) |
>| 6 | - | - |
>| 7 | Claude | Patch der beiden Plugin-Fehler |
>| Abgabe | Claude | Skript zum Erstellen der Diff-Datei [Diff_Burrows.pdf](docs/Diff_Burrows.pdf) |
>| alle | Claude | Dokumentation überprüft (Links, Tippfehler) |
>| alle | Gemini | Recherche |
