package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.model.Data;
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

	/*
	 * Ab hier: Testfälle aus Aufgabe 5 (Glass-Box-Test). Sie wurden ergänzt,
	 * weil JaCoCo hier noch rote oder gelbe Zeilen angezeigt hat.
	 */

	// Hilfsmethode: Sitzung mit Protokoll an einem Tag im März 2030
	private Protocol neuesProtokoll(int tag) {
		Calendar datum = new GregorianCalendar(2030, Calendar.MARCH, tag, 10, 0);
		Meeting meet = Application.getInstance().getMeetingMgmt().addMeeting(datum, datum, datum, "Raum 1");
		return Application.getInstance().getProtocolMgmt().setProtocol(datum, datum, datum, "Raum 1", meet);
	}

	// Hilfsmethode: Sitzung ohne Protokoll (wird in den Schleifen übersprungen)
	private void sitzungOhneProtokoll() {
		Calendar datum = new GregorianCalendar(2030, Calendar.APRIL, 1, 10, 0);
		Application.getInstance().getMeetingMgmt().addMeeting(datum, datum, datum, "Raum 2");
	}

	// Hilfsmethode: direkter Zugriff auf die gespeicherte Liste, so wie sie
	// z. B. aus einer geladenen Datei kommt
	private List<String> gespeicherteListe() {
		return Data.getInstance().getResiData().getReview().getSeverities().getSeverities();
	}

	// L1 mit mehreren Sitzungen: Sitzung ohne Protokoll wird übersprungen,
	// ein Befund mit anderem Schweregrad bleibt unverändert
	@Test
	public void schweregradEntfernenMitMehrerenSitzungen() {
		Protocol prot = neuesProtokoll(10);
		sitzungOhneProtokoll();
		Finding f1 = Application.getInstance().getFindingMgmt().addFinding("Fehler 1", "Main error", prot);
		Finding f2 = Application.getInstance().getFindingMgmt().addFinding("Fehler 2", "Good", prot);

		sevMgmt.removeSeverity("Main error");

		assertEquals("Critical error", f1.getSeverity());
		assertEquals("Good", f2.getSeverity());
	}

	// Unbekannten Schweregrad entfernen -> es passiert nichts
	@Test
	public void unbekanntenSchweregradEntfernen() {
		assertTrue(sevMgmt.isSeverityRemovable("Gibt es nicht"));

		sevMgmt.removeSeverity("Gibt es nicht");

		assertEquals(6, sevMgmt.getSeverities().size());
	}

	/*
	 * editSeverity(alt, neu):
	 * - alter Name vorhanden, neuer Name neu -> wird an derselben Stelle
	 * umbenannt, Befunde bekommen den neuen Namen
	 * - alter Name vorhanden, neuer Name gibt es schon -> alter wird entfernt
	 * - alter Name gibt es nicht -> keine Änderung
	 */
	@Test
	public void schweregradUmbenennen() {
		Protocol prot = neuesProtokoll(10);
		sitzungOhneProtokoll();
		Finding f1 = Application.getInstance().getFindingMgmt().addFinding("Fehler 1", "Main error", prot);
		Finding f2 = Application.getInstance().getFindingMgmt().addFinding("Fehler 2", "Good", prot);

		sevMgmt.editSeverity("Main error", " Fehler Typ A ");

		assertEquals(6, sevMgmt.getNumberOfSeverities());
		assertEquals("Fehler Typ A", gespeicherteListe().get(2));
		assertEquals("Fehler Typ A", f1.getSeverity());
		assertEquals("Good", f2.getSeverity());
	}

	@Test
	public void schweregradAufVorhandenenNamenUmbenennen() {
		sevMgmt.editSeverity("Main error", "Good");

		assertEquals(5, sevMgmt.getNumberOfSeverities());
		assertFalse(sevMgmt.isSeverity("Main error"));
	}

	@Test
	public void unbekanntenSchweregradUmbenennen() {
		sevMgmt.editSeverity("Gibt es nicht", "Neu");

		assertEquals(6, sevMgmt.getNumberOfSeverities());
		assertFalse(sevMgmt.isSeverity("Neu"));
	}

	// Verschieben: jeweils einmal mit Bewegung und einmal am Rand
	@Test
	public void schweregradeVerschieben() {
		sevMgmt.pushUpSeverity("Critical error"); // Critical, Not rated, ...
		assertTrue(sevMgmt.isTopSeverity("Critical error"));
		assertFalse(sevMgmt.isTopSeverity("Not rated"));

		sevMgmt.pushDownSeverity("Critical error"); // Not rated, Critical, ...
		assertEquals("Critical error", gespeicherteListe().get(1));

		sevMgmt.pushDownSeverity("Good"); // letzter bleibt unten
		sevMgmt.pushBottomSeverity("Good"); // letzter bleibt unten
		assertTrue(sevMgmt.isBottomSeverity("Good"));

		sevMgmt.pushTopSeverity("Good"); // Good, Not rated, Critical, ...
		sevMgmt.pushTopSeverity("Good"); // erster bleibt oben
		assertEquals("Good", gespeicherteListe().get(0));
		assertEquals("Not rated", gespeicherteListe().get(1));
	}

	/*
	 * validateSeverities(): wird beim Laden aufgerufen. Ein Befund mit einem
	 * Schweregrad, den es im Review nicht gibt, bekommt den obersten.
	 */
	@Test
	public void ungueltigeSchweregradeKorrigieren() {
		Protocol prot = neuesProtokoll(10);
		sitzungOhneProtokoll();
		Finding falsch = Application.getInstance().getFindingMgmt().addFinding("Fehler 1", "Main error", prot);
		Finding richtig = Application.getInstance().getFindingMgmt().addFinding("Fehler 2", "Good", prot);
		falsch.setSeverity("Gibt es nicht");

		sevMgmt.validateSeverities();

		assertEquals("Not rated", falsch.getSeverity());
		assertEquals("Good", richtig.getSeverity());
	}

	/*
	 * updateSeverities(): wird beim Laden aufgerufen und bereinigt Namen, die
	 * z. B. Leerzeichen am Rand haben.
	 * - " Neu " gibt es noch nicht -> wird zu "Neu", Befund wird angepasst
	 * - " Good " gibt es schon als "Good" -> wird einfach entfernt
	 */
	@Test
	public void schweregradeBeimLadenBereinigen() {
		Protocol prot = neuesProtokoll(10);
		sitzungOhneProtokoll();
		gespeicherteListe().add(" Neu ");
		gespeicherteListe().add(" Good ");
		Finding f1 = Application.getInstance().getFindingMgmt().addFinding("Fehler 1", "Main error", prot);
		Finding f2 = Application.getInstance().getFindingMgmt().addFinding("Fehler 2", "Good", prot);
		f1.setSeverity(" Neu ");

		sevMgmt.updateSeverities();

		assertEquals(7, gespeicherteListe().size());
		assertEquals("Neu", gespeicherteListe().get(6));
		assertEquals("Neu", f1.getSeverity());
		assertEquals("Good", f2.getSeverity());
	}
}
