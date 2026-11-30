package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.util.Calendar;
import java.util.GregorianCalendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
}
