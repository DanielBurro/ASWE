package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.model.Data;
import org.revager.app.model.schema.Aspect;
import org.revager.app.model.schema.Finding;
import org.revager.app.model.schema.Meeting;
import org.revager.app.model.schema.Protocol;

/**
 * Tests für die Klasse FindingManagement (Befunde im Protokoll).
 *
 * Anfangszustand jedes Tests: neues Review mit einer Sitzung und einem leeren
 * Protokoll.
 */
public class FindingManagementTest {

	private FindingManagement findMgmt;
	private ProtocolManagement protMgmt;
	private Protocol prot;

	@BeforeEach
	public void setUp() {
		TestHelper.neuesReview();
		findMgmt = Application.getInstance().getFindingMgmt();
		protMgmt = Application.getInstance().getProtocolMgmt();
		prot = neuesProtokoll(10);
	}

	// Hilfsmethode: legt eine Sitzung im März 2030 mit Protokoll an
	private Protocol neuesProtokoll(int tag) {
		Calendar datum = new GregorianCalendar(2030, Calendar.MARCH, tag, 10, 0);
		Meeting meet = Application.getInstance().getMeetingMgmt().addMeeting(datum, datum, datum, "Raum 1");
		return protMgmt.setProtocol(datum, datum, datum, "Raum 1", meet);
	}

	/*
	 * addFinding(): Nummerierung der Befunde
	 * - Befunde im selben Protokoll -> fortlaufende Nummern
	 * - Befunde in verschiedenen Protokollen -> Nummern laufen weiter
	 */
	@Test
	public void befundeBekommenFortlaufendeNummern() {
		Finding f1 = findMgmt.addFinding("Fehler 1", "Main error", prot);
		Finding f2 = findMgmt.addFinding("Fehler 2", "Minor error", prot);

		assertEquals(1, f1.getId());
		assertEquals(2, f2.getId());
		assertEquals(2, findMgmt.getNumberOfFindings(prot));
	}

	@Test
	public void nummernLaufenUeberProtokolleWeiter() {
		Protocol prot2 = neuesProtokoll(20);

		findMgmt.addFinding("Fehler 1", "Main error", prot);
		Finding f2 = findMgmt.addFinding("Fehler 2", "Main error", prot2);

		assertEquals(2, f2.getId());
	}

	// Derselbe Befund kann nicht zweimal ins Protokoll eingetragen werden
	@Test
	public void befundWirdNichtDoppeltEingetragen() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);

		assertEquals(null, findMgmt.addFinding(f, prot));
		assertEquals(1, findMgmt.getNumberOfFindings(prot));
	}

	/*
	 * isFindingNotComplete(): Äquivalenzklassen für die Beschreibung
	 * - B1: Text -> vollständig (false)
	 * - B2: leer oder nur Leerzeichen -> unvollständig (true)
	 * - B3: null -> wird zu "", also unvollständig (true)
	 */
	@Test
	public void befundMitBeschreibungIstVollstaendig() {
		Finding f = findMgmt.addFinding("Variable falsch benannt", "Minor error", prot);

		assertFalse(findMgmt.isFindingNotComplete(f));
	}

	@Test
	public void befundOhneBeschreibungIstUnvollstaendig() {
		Finding leer = findMgmt.addFinding("", "Minor error", prot);
		Finding leerzeichen = findMgmt.addFinding("   ", "Minor error", prot);

		assertTrue(findMgmt.isFindingNotComplete(leer));
		assertTrue(findMgmt.isFindingNotComplete(leerzeichen));
	}

	@Test
	public void beschreibungNullWirdZuLeeremText() {
		Finding f = findMgmt.addFinding(null, "Minor error", prot);

		assertEquals("", f.getDescription());
		assertTrue(findMgmt.isFindingNotComplete(f));
	}

	/*
	 * areAllFindingsComplete(): Äquivalenzklassen
	 * - C1: keine Befunde -> true
	 * - C2: alle Befunde haben eine Beschreibung -> true
	 * - C3: mindestens ein Befund ohne Beschreibung -> false
	 */
	@Test
	public void protokollOhneBefundeIstVollstaendig() {
		assertTrue(findMgmt.areAllFindingsComplete(prot));
	}

	@Test
	public void alleBefundeVollstaendig() {
		findMgmt.addFinding("Fehler 1", "Main error", prot);
		findMgmt.addFinding("Fehler 2", "Main error", prot);

		assertTrue(findMgmt.areAllFindingsComplete(prot));
	}

	@Test
	public void einBefundUnvollstaendig() {
		findMgmt.addFinding("Fehler 1", "Main error", prot);
		findMgmt.addFinding("", "Main error", prot);

		assertFalse(findMgmt.areAllFindingsComplete(prot));
	}

	/*
	 * Reihenfolge der Befunde ändern. Fehler passieren oft am Anfang und am
	 * Ende einer Liste, deshalb wird vor allem dort getestet.
	 */

	// erster Befund ganz nach unten -> steht danach am Ende
	@Test
	public void erstenBefundNachUntenSchieben() {
		Finding f1 = findMgmt.addFinding("Fehler 1", "Main error", prot);
		Finding f2 = findMgmt.addFinding("Fehler 2", "Main error", prot);
		Finding f3 = findMgmt.addFinding("Fehler 3", "Main error", prot);

		findMgmt.pushBottomFinding(f1, prot);

		assertSame(f2, prot.getFindings().get(0));
		assertSame(f3, prot.getFindings().get(1));
		assertSame(f1, prot.getFindings().get(2));
	}

	// erster Befund nach oben -> bleibt, wo er ist
	@Test
	public void erstenBefundNachObenSchieben() {
		Finding f1 = findMgmt.addFinding("Fehler 1", "Main error", prot);
		findMgmt.addFinding("Fehler 2", "Main error", prot);

		findMgmt.pushUpFinding(f1, prot);

		assertSame(f1, prot.getFindings().get(0));
	}

	// letzter Befund nach unten -> bleibt, wo er ist
	@Test
	public void letztenBefundNachUntenSchieben() {
		findMgmt.addFinding("Fehler 1", "Main error", prot);
		Finding f2 = findMgmt.addFinding("Fehler 2", "Main error", prot);

		findMgmt.pushDownFinding(f2, prot);

		assertSame(f2, prot.getFindings().get(1));
	}

	/*
	 * addExtReference(bild, dateiname, befund): Äquivalenzklassen für den
	 * Dateinamen (wird vom Benutzer eingetippt)
	 * - D1 gültig: normaler Name -> Bild wird angehängt
	 * - D2 ungültig: null, leer oder nur Leerzeichen
	 * - D3 ungültig: "." oder ".."
	 * - D4 ungültig: enthält ein verbotenes Zeichen wie / oder :
	 */
	@Test
	public void bildMitGueltigemNamenAnhaengen() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);
		BufferedImage bild = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

		assertTrue(findMgmt.addExtReference(bild, "screenshot", f));
		assertEquals(1, f.getExternalReferences().size());
	}

	@Test
	public void bildMitLeeremNamenWirdAbgelehnt() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);
		BufferedImage bild = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

		assertThrows(IllegalArgumentException.class, () -> findMgmt.addExtReference(bild, null, f));
		assertThrows(IllegalArgumentException.class, () -> findMgmt.addExtReference(bild, "", f));
		assertThrows(IllegalArgumentException.class, () -> findMgmt.addExtReference(bild, "  ", f));
		assertEquals(0, f.getExternalReferences().size());
	}

	@Test
	public void bildMitPunktAlsNamenWirdAbgelehnt() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);
		BufferedImage bild = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

		assertThrows(IllegalArgumentException.class, () -> findMgmt.addExtReference(bild, ".", f));
		assertThrows(IllegalArgumentException.class, () -> findMgmt.addExtReference(bild, "..", f));
	}

	@Test
	public void bildMitVerbotenemZeichenWirdAbgelehnt() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);
		BufferedImage bild = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);

		assertThrows(IllegalArgumentException.class, () -> findMgmt.addExtReference(bild, "../bild", f));
		assertThrows(IllegalArgumentException.class, () -> findMgmt.addExtReference(bild, "C:bild", f));
		assertEquals(0, f.getExternalReferences().size());
	}

	/*
	 * Ab hier: Testfälle aus Aufgabe 5 (Glass-Box-Test). Sie wurden ergänzt,
	 * weil JaCoCo hier noch rote oder gelbe Zeilen angezeigt hat.
	 */

	// getLastId(): eine Sitzung ohne Protokoll wird übersprungen
	@Test
	public void sitzungOhneProtokollStoertNummerierungNicht() {
		Calendar datum = new GregorianCalendar(2030, Calendar.APRIL, 1, 10, 0);
		Application.getInstance().getMeetingMgmt().addMeeting(datum, datum, datum, "Raum 2");

		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);

		assertEquals(1, f.getId());
	}

	// getLastId(): die größte Nummer steht nicht immer am Ende der Liste.
	// Dafür wird Befund 2 nach oben geschoben (Zweig "id > lastId" ist dann
	// einmal falsch). Gleichzeitig wird pushUpFinding() mit einem Befund
	// getestet, der wirklich nach oben rutscht.
	@Test
	public void nummerStimmtAuchNachVerschieben() {
		Finding f1 = findMgmt.addFinding("Fehler 1", "Main error", prot);
		Finding f2 = findMgmt.addFinding("Fehler 2", "Main error", prot);

		findMgmt.pushUpFinding(f2, prot);
		Finding f3 = findMgmt.addFinding("Fehler 3", "Main error", prot);

		assertSame(f2, prot.getFindings().get(0));
		assertSame(f1, prot.getFindings().get(1));
		assertEquals(3, f3.getId());
	}

	// pushDownFinding() und pushTopFinding() mit Befunden, die sich bewegen,
	// pushTopFinding() und pushBottomFinding() mit Befunden, die schon am
	// Rand stehen
	@Test
	public void befundeVerschieben() {
		Finding f1 = findMgmt.addFinding("Fehler 1", "Main error", prot);
		Finding f2 = findMgmt.addFinding("Fehler 2", "Main error", prot);
		Finding f3 = findMgmt.addFinding("Fehler 3", "Main error", prot);

		findMgmt.pushDownFinding(f1, prot); // 2, 1, 3
		assertSame(f1, prot.getFindings().get(1));

		findMgmt.pushTopFinding(f3, prot); // 3, 2, 1
		assertSame(f3, prot.getFindings().get(0));

		findMgmt.pushTopFinding(f3, prot); // bleibt 3, 2, 1
		findMgmt.pushBottomFinding(f1, prot); // bleibt 3, 2, 1
		assertSame(f3, prot.getFindings().get(0));
		assertSame(f2, prot.getFindings().get(1));
		assertSame(f1, prot.getFindings().get(2));
	}

	// getFinding(): Nummer vorhanden / nicht vorhanden
	@Test
	public void befundUeberNummerFinden() {
		findMgmt.addFinding("Fehler 1", "Main error", prot);
		Finding f2 = findMgmt.addFinding("Fehler 2", "Main error", prot);

		assertSame(f2, findMgmt.getFinding(2, prot));
		assertEquals(null, findMgmt.getFinding(99, prot));
	}

	@Test
	public void befundEntfernen() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);

		findMgmt.removeFinding(f, prot);

		assertEquals(0, findMgmt.getFindings(prot).size());
	}

	/*
	 * isFindingEmpty(): ein Befund ist nur leer, wenn alle vier Teile leer
	 * sind. Wegen && braucht man für jeden Teil einen eigenen Fall, damit
	 * jeder Zweig einmal vorkommt.
	 */
	@Test
	public void leererBefund() {
		Finding leer = findMgmt.addFinding("", "Main error", prot);
		assertTrue(findMgmt.isFindingEmpty(leer));

		Finding nurAspekt = findMgmt.addFinding("", "Main error", prot);
		findMgmt.addAspect("Namen sinnvoll?", nurAspekt);
		assertFalse(findMgmt.isFindingEmpty(nurAspekt));

		Finding nurBeschreibung = findMgmt.addFinding("Fehler", "Main error", prot);
		assertFalse(findMgmt.isFindingEmpty(nurBeschreibung));

		Finding nurAnhang = findMgmt.addFinding("", "Main error", prot);
		nurAnhang.addExternalReferences("bild.png");
		assertFalse(findMgmt.isFindingEmpty(nurAnhang));

		Finding nurReferenz = findMgmt.addFinding("", "Main error", prot);
		findMgmt.addReference("Zeile 12", nurReferenz);
		assertFalse(findMgmt.isFindingEmpty(nurReferenz));
	}

	// Schweregrad wird in der eingestellten Sprache zurückgegeben
	@Test
	public void schweregradUebersetzt() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);

		assertEquals(Data.translate("Main error"), findMgmt.getLocalizedSeverity(f));
	}

	/*
	 * Referenzen (z. B. Zeilennummern): hinzufügen, doppelt hinzufügen,
	 * ändern (vorhanden / nicht vorhanden), entfernen
	 */
	@Test
	public void referenzenBearbeiten() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);

		findMgmt.addReference("Zeile 12", f);
		findMgmt.addReference("Zeile 12", f);
		assertEquals(1, findMgmt.getReferences(f).size());

		findMgmt.editReference("Zeile 12", "Zeile 13", f);
		findMgmt.editReference("gibt es nicht", "Zeile 14", f);
		assertEquals("Zeile 13", findMgmt.getReferences(f).get(0));
		assertEquals(1, findMgmt.getReferences(f).size());

		findMgmt.removeReference("Zeile 13", f);
		assertEquals(0, findMgmt.getReferences(f).size());
	}

	// Aspekte: als Aspect-Objekt, als Text, doppelt, entfernen
	@Test
	public void aspekteBearbeiten() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);
		Aspect asp = new Aspect();
		asp.setDirective("Kommentare vorhanden?");
		asp.setCategory("Code");

		findMgmt.addAspect(asp, f);
		findMgmt.addAspect(asp, f);
		findMgmt.addAspect("Namen sinnvoll?", f);
		findMgmt.addAspect("Namen sinnvoll?", f);

		assertEquals(2, findMgmt.getAspects(f).size());
		assertEquals("Kommentare vorhanden? (Code)", findMgmt.getAspects(f).get(0));

		findMgmt.removeAspect("Namen sinnvoll?", f);
		assertEquals(1, findMgmt.getAspects(f).size());
	}

	// Bild anhängen, als Datei abfragen und wieder entfernen
	@Test
	public void anhangAbfragenUndEntfernen() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);
		findMgmt.addExtReference(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB), "anhang", f);

		List<File> dateien = findMgmt.getExtReferences(f);
		assertEquals(1, dateien.size());
		assertTrue(dateien.get(0).exists());

		findMgmt.removeExtReference(dateien.get(0), f);
		assertEquals(0, f.getExternalReferences().size());
		assertFalse(dateien.get(0).exists());
	}

	// addExtReference(datei): Datei existiert nicht -> Kopieren schlägt fehl
	@Test
	public void nichtVorhandeneDateiAnhaengen() {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);

		assertFalse(findMgmt.addExtReference(new File("gibtEsNicht.png"), f));
		assertEquals(0, f.getExternalReferences().size());
	}

	/*
	 * addExtReference(bild, name): das Bild kann nicht geschrieben werden
	 * (IOException). Dafür lege ich im Arbeitsordner einen Ordner an, der
	 * genauso heißt wie das Bild. Damit Java den Ordner nicht einfach löscht,
	 * liegt noch eine Datei darin.
	 */
	@Test
	public void bildKannNichtGeschriebenWerden() throws Exception {
		Finding f = findMgmt.addFinding("Fehler", "Main error", prot);
		File ordner = new File(Data.getInstance().getAppData().getAppDataPath()
				+ Data.getInstance().getResource("workDirectoryName"), "kaputt.png");
		ordner.mkdirs();
		new File(ordner, "datei.txt").createNewFile();

		assertFalse(findMgmt.addExtReference(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB), "kaputt", f));
		assertEquals(0, f.getExternalReferences().size());
	}
}
