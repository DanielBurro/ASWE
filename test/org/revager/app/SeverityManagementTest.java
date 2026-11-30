package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.GregorianCalendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.model.schema.Finding;
import org.revager.app.model.schema.Meeting;
import org.revager.app.model.schema.Protocol;

/**
 * Tests für die Klasse SeverityManagement (Schweregrade der Befunde).
 *
 * Anfangszustand jedes Tests: neues Review mit den 6 Standard-Schweregraden
 * "Not rated", "Critical error", "Main error", "Minor error", "Rather no
 * error", "Good".
 *
 * Äquivalenzklassen für addSeverity(name):
 * - S1: neuer Name -> wird hinten angehängt
 * - S2: Name gibt es schon -> keine Änderung
 * - S3: Name gibt es schon, aber mit Leerzeichen drumherum -> keine Änderung
 *
 * Äquivalenzklassen für removeSeverity(name):
 * - L1: es gibt mehr als einen Schweregrad -> wird entfernt, Befunde mit
 * diesem Schweregrad bekommen den Nachbarn
 * - L2: es gibt nur noch einen Schweregrad -> wird nicht entfernt
 */
public class SeverityManagementTest {

	private SeverityManagement sevMgmt;

	@BeforeEach
	public void setUp() {
		TestHelper.neuesReview();
		sevMgmt = Application.getInstance().getSeverityMgmt();
	}

	@Test
	public void neuesReviewHatSechsSchweregrade() {
		assertEquals(6, sevMgmt.getSeverities().size());
		assertTrue(sevMgmt.isSeverity("Main error"));
		assertFalse(sevMgmt.isSeverity("Gibt es nicht"));
	}

	// S1
	@Test
	public void neuenSchweregradHinzufuegen() {
		sevMgmt.addSeverity("Schoenheitsfehler");

		assertEquals(7, sevMgmt.getSeverities().size());
		assertEquals("Schoenheitsfehler", sevMgmt.getSeverities().get(6));
	}

	// S2
	@Test
	public void vorhandenenSchweregradNichtDoppeltHinzufuegen() {
		sevMgmt.addSeverity("Good");

		assertEquals(6, sevMgmt.getSeverities().size());
	}

	// S3: Leerzeichen am Rand werden vorher entfernt
	@Test
	public void schweregradMitLeerzeichenNichtDoppeltHinzufuegen() {
		sevMgmt.addSeverity("  Good  ");

		assertEquals(6, sevMgmt.getSeverities().size());
	}

	// L1: Befund mit "Main error" bekommt den Schweregrad davor
	@Test
	public void schweregradEntfernenErsetztSchweregradDerBefunde() {
		Calendar tag = new GregorianCalendar(2030, Calendar.MARCH, 10, 10, 0);
		Meeting meet = Application.getInstance().getMeetingMgmt().addMeeting(tag, tag, tag, "Raum 1");
		Protocol prot = Application.getInstance().getProtocolMgmt().setProtocol(tag, tag, tag, "Raum 1", meet);
		Finding f = Application.getInstance().getFindingMgmt().addFinding("Fehler", "Main error", prot);

		sevMgmt.removeSeverity("Main error");

		assertEquals(5, sevMgmt.getSeverities().size());
		assertFalse(sevMgmt.isSeverity("Main error"));
		assertEquals("Critical error", f.getSeverity());
	}

	// L2: Grenzwert, der letzte Schweregrad bleibt immer übrig
	@Test
	public void letzterSchweregradKannNichtEntferntWerden() {
		sevMgmt.removeSeverity("Not rated");
		sevMgmt.removeSeverity("Critical error");
		sevMgmt.removeSeverity("Main error");
		sevMgmt.removeSeverity("Minor error");
		sevMgmt.removeSeverity("Rather no error");

		assertFalse(sevMgmt.isSeverityRemovable("Good"));
		sevMgmt.removeSeverity("Good");

		assertEquals(1, sevMgmt.getSeverities().size());
	}

	// Reihenfolge: oberster nach oben bleibt oben, oberster ganz nach unten
	// steht danach am Ende
	@Test
	public void reihenfolgeAendern() {
		sevMgmt.pushUpSeverity("Not rated");
		assertTrue(sevMgmt.isTopSeverity("Not rated"));

		sevMgmt.pushBottomSeverity("Not rated");
		assertTrue(sevMgmt.isBottomSeverity("Not rated"));
		assertEquals(6, sevMgmt.getSeverities().size());
	}
}
