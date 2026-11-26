# Advanced SWE Abgabe

## Aufgabe 2
Lesen Sie die gesamte Webseite des Legacy-Software-Projekts revager:
https://revager-org.github.io/

---
a) Richten Sie sich ein eigenes Git-Repository ein. Downloaden Sie den Code von revager und fügen Sie ihn Ihrem Repository hinzu. Machen Sie sich mit der Implementierung der Anwendung vertraut und versuchen Sie, sie bottom-up und top-down zu verstehen. Es handelt sich um eine alte Implementierung von 2009.

>Ich habe zunächst ein Fork von dem Git-Repository [revagar-org](https://github.com/revager-org/revager) angelegt. Anschließend habe ich es auf meinen ```git clone [...]``` lokal geklont. Somit ist ein Download des Codes von dem gegebenen Link entfallen.

>**Top-Down:** Auf der Website steht, dass Revager Software-Reviews unterstützt. Das Programm hat zwei Modi: einen für den Moderator, der das Review plant, und einen für den Notar, der in der Sitzung mitschreibt. Man kann Teilnehmer, Prüfaspekte und Sitzungen anlegen und die gefundenen Fehler mit einem Schweregrad ins Protokoll eintragen. Am Ende lässt sich alles speichern oder als PDF bzw. CSV exportieren. Im Code lassen sich diese Befunde ziemlich gut wieder erkennen. Das Paket `gui` enthält die Oberfläche, `app` die eigentliche Logik (zum Beispiel FindingManagement für die Befunde), `app/model` die Daten und `io` das Speichern und Laden. Die Fachbegriffe aus der Hilfe gibt es fast eins zu eins als Klassen, zum Beispiel `Review`, `Attendee`, `Meeting`, `Protocol` und `Finding`.

<!-- TODO: Top-Down weiter ausführen und Bottom-Up ergänzen. (Kombination einführen?) -->

---
b) Richten Sie sich lokal eine IDE Ihrer Wahl ein (z. B. IntelliJ IDEA), portieren Sie den Code auf eine aktuelle Java-Version und compilieren und starten Sie die Anwendung.

>1. Zunächst von Java 1.8 auf 21 akutalisiert werden. Das macht man in für die JRE in [.classpath:4](.classpath#L4) für Ant in der [build.xml:7-8](build.xml#L7-8).

>2. In build.xml muss zusätzlich noch ein Fehler behoben werden. [build.xml:32](build.xml#L32) verweist für die lib.swingx auf ```${dir.lib.dev}/swingx-1.6.1.jar>```, dabei ist ```${dir.lib}/swingx-1.6.1.jar``` richtig.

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
<!-- TODO --> c) Probieren Sie die Anwendung aus, geben Sie Daten ein, speichern und laden Sie Daten, editieren und exportieren Sie Daten.