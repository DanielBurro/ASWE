## Aufgabe 2 - Programmeinrichtung und Programmverstehen
### Lesen Sie die gesamte Webseite des Legacy-Software-Projekts revager: https://revager-org.github.io/

---
### a) Richten Sie sich ein eigenes Git-Repository ein. Downloaden Sie den Code von revager und fügen Sie ihn Ihrem Repository hinzu. Machen Sie sich mit der Implementierung der Anwendung vertraut und versuchen Sie, sie bottom-up und top-down zu verstehen. Es handelt sich um eine alte Implementierung von 2009.

> #### Repository einrichten
>Ich habe zunächst einen Fork von dem Git-Repository [revager-org](https://github.com/revager-org/revager) angelegt. Anschließend habe ich es mittels ```git clone [...]``` auf meinen Rechner lokal geklont. Somit ist ein Download des Codes von dem gegebenen Link entfallen.

> #### Top-Down:
>Auf der Website steht, dass Revager Software-Reviews unterstützt. Das Programm hat zwei Modi: einen für den Moderator, der das Review plant, und einen für den Notar, der in der Sitzung mitschreibt. Man kann Teilnehmer, Prüfaspekte und Sitzungen anlegen und die gefundenen Fehler mit einem Schweregrad ins Protokoll eintragen. Am Ende lässt sich alles speichern oder als PDF bzw. CSV exportieren. Im Code lassen sich diese Befunde ziemlich gut wieder erkennen. Das Paket `gui` enthält die Oberfläche, `app` die eigentliche Logik (zum Beispiel FindingManagement für die Befunde), `app/model` die Daten und `io` das Speichern und Laden. Die Fachbegriffe aus der Hilfe gibt es fast eins zu eins als Klassen, zum Beispiel `Review`, `Attendee`, `Meeting`, `Protocol` und `Finding`.

> #### Bottom-Up
>Ich habe mir einzelne Methoden angeschaut, zum Beispiel `addFinding` in `FindingManagement`. Die Methode hängt einen Befund an ein Protokoll, gibt ihm eine Nummer und ruft danach `fireDataChanged()` auf. Ich wusste erst nicht, wofür dieser letzte Aufruf da ist. Dann habe ich gesehen, dass die Datenklasse `ResiData` von `Observable` erbt und die Oberfläche sich dort als Beobachter anmeldet. Jedes Mal, wenn sich Daten ändern, bekommt die GUI also Bescheid und merkt sich, dass es ungespeicherte Änderungen gibt. \
>Beim Speichern war es ähnlich: Von `SaveReviewAction` bin ich über einen Worker zu ApplicationControl.storeReview gekommen, und von dort zu `XMLResiIO`. Dabei habe ich gemerkt, dass ein Review als XML gespeichert wird. Endet der Dateiname auf `.rev`, packt das Programm die XML-Datei und die Anhänge zusammen in ein ZIP. Aus vielen kleinen Stellen ergibt sich so nach und nach das Bild, wie das Programm aufgebaut ist.

---
### b) Richten Sie sich lokal eine IDE Ihrer Wahl ein (z. B. IntelliJ IDEA), portieren Sie den Code auf eine aktuelle Java-Version und compilieren und starten Sie die Anwendung.

>1. Zunächst muss die Java-Version von 1.8 auf 21 aktualisiert werden. Für die JRE geschieht das in [.classpath:5](../.classpath#L5), für Ant in der [build.xml:7-8](../build.xml#L7-L8).

>2. In build.xml muss zusätzlich noch ein Fehler behoben werden. [build.xml:32](../build.xml#L32) verweist für die lib.swingx auf ```${dir.lib.dev}/swingx-1.6.1.jar```, dabei ist ```${dir.lib}/swingx-1.6.1.jar``` richtig.

>3. Nach dem Öffnen in VS Code mit installiertem JDK 21 zeigte das Problems-Panel 259 Fehler, alle in denselben Dateien. Das Projekt verwendet JAXB (javax.xml.bind), um Review-Dateien als XML zu lesen und zu schreiben. JAXB war bis Java 8 Teil des JDK. Mit Java 11 wurde es mittels JEP 320 entfernt. Auf Java 21 fehlen die Klassen deshalb. Das heißt alles, was sie benutzt, lässt sich nicht kompilieren. Die Herausforderung bestand darin herauszufinden, welche Abhängigkeiten nun benötigt werden, um die Pakete wieder hinzuzufügen. JAXB mit dem import javax deutet darauf hin, dass es die Versionen 2.3._ benutzt (also die alte Version). Ist Maven installiert, kann man einen separaten Ordner mit einer simplen pom.xml anlegen, wo nur die jaxb-runtime als Abhängigkeit vorhanden ist. Mit dem Befehl ```mvn dependency:copy-dependencies``` werden alle benötigten Abhängigkeiten automatisch ermittelt. Die jar-Dateien können in den lib-Ordner verschoben werden. Der temporäre Ordner kann danach wieder gelöscht werden.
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

>5. In ```.classpath``` steht JavaSE-21, aber VS Code wusste nicht, welches installierte JDK damit gemeint ist. Deshalb hat es mit dem mitgebrachten Java 25 kompiliert, und gestartet wurde die App mit dem installierten Java 21. Java 21 kann Klassen von Java 25 nicht lesen. Daher sollte in .vscode/settings.json festgelegt werden, welches JDK zu JavaSE-21 gehört:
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
>Anschließend habe ich das Review einmal als .rev gespeichert. Die .rev-Datei ist eine ZIP mit allen Anhängen. Danach habe ich ein neues, leeres Review angelegt und die zuvor gespeicherte Datei wieder geöffnet. \
>Zum Schluss habe ich das Protokoll als PDF und die Befunde als CSV exportiert und Einladungen für die Teilnehmer erstellt. In den erzeugten Dateien standen die eingegebenen Daten richtig drin.