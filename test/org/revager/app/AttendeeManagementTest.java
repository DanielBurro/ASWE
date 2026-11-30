package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.GregorianCalendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.model.schema.Attendee;
import org.revager.app.model.schema.Meeting;
import org.revager.app.model.schema.Protocol;
import org.revager.app.model.schema.Role;

/**
 * Tests für die Klasse AttendeeManagement (Teilnehmer verwalten).
 *
 * Anfangszustand jedes Tests: neues, leeres Review.
 *
 * Äquivalenzklassen für addAttendee(name, kontakt, rolle, aspekte):
 *
 * Name:
 * - N1 gültig: normaler Name (1 bis 100 Zeichen) -> wird hinzugefügt
 * - N2 gültig: genau 100 Zeichen (Grenzwert) -> wird hinzugefügt
 * - N3 ungültig: 101 Zeichen (Grenzwert) -> IllegalArgumentException
 * - N4 ungültig: leer oder nur Leerzeichen -> IllegalArgumentException
 * - N5 ungültig: null -> IllegalArgumentException
 *
 * Kontakt:
 * - K1 gültig: Text -> wird übernommen
 * - K2 gültig: null -> wird zu ""
 *
 * Rolle:
 * - R1 gültig: eine Rolle -> wird hinzugefügt
 * - R2 ungültig: null -> IllegalArgumentException
 *
 * Bestand:
 * - B1 Teilnehmer gibt es noch nicht -> wird hinzugefügt, bekommt neue Id
 * - B2 gleicher Teilnehmer gibt es schon -> null, Liste unverändert
 */
public class AttendeeManagementTest {

	private AttendeeManagement attMgmt;

	@BeforeEach
	public void setUp() {
		TestHelper.neuesReview();
		attMgmt = Application.getInstance().getAttendeeMgmt();
	}

	// Ein neues Review hat keine Teilnehmer. Der interne Dummy-Teilnehmer darf
	// nicht mitgezählt werden.
	@Test
	public void neuesReviewHatKeineTeilnehmer() {
		assertEquals(0, attMgmt.getNumberOfAttendees());
	}

	// N1, K1, R1, B1: normaler Teilnehmer wird hinzugefügt
	@Test
	public void gueltigerTeilnehmerWirdHinzugefuegt() {
		Attendee att = attMgmt.addAttendee("Max Mustermann", "max@test.de", Role.REVIEWER, null);

		assertNotNull(att);
		assertEquals(1, attMgmt.getNumberOfAttendees());
		assertEquals("Max Mustermann", att.getName());
		assertEquals("max@test.de", att.getContact());
		assertEquals(Role.REVIEWER, att.getRole());
	}

	// N2: Grenzwert, genau 100 Zeichen sind noch erlaubt
	@Test
	public void nameMitGenau100ZeichenIstErlaubt() {
		String name = "a".repeat(100);

		Attendee att = attMgmt.addAttendee(name, "", Role.AUTHOR, null);

		assertNotNull(att);
		assertEquals(1, attMgmt.getNumberOfAttendees());
	}

	// N3: Grenzwert, 101 Zeichen passen nicht mehr in die Datenbank
	@Test
	public void nameMit101ZeichenWirdAbgelehnt() {
		String name = "a".repeat(101);

		assertThrows(IllegalArgumentException.class, () -> attMgmt.addAttendee(name, "", Role.AUTHOR, null));
		assertEquals(0, attMgmt.getNumberOfAttendees());
	}

	// N4: leerer Name und Name nur aus Leerzeichen
	@Test
	public void leererNameWirdAbgelehnt() {
		assertThrows(IllegalArgumentException.class, () -> attMgmt.addAttendee("", "", Role.REVIEWER, null));
		assertThrows(IllegalArgumentException.class, () -> attMgmt.addAttendee("   ", "", Role.REVIEWER, null));
		assertEquals(0, attMgmt.getNumberOfAttendees());
	}

	// N5: Name ist null
	@Test
	public void nameNullWirdAbgelehnt() {
		assertThrows(IllegalArgumentException.class, () -> attMgmt.addAttendee(null, "", Role.REVIEWER, null));
	}

	// K2: fehlender Kontakt wird durch einen leeren Text ersetzt
	@Test
	public void kontaktNullWirdZuLeeremText() {
		Attendee att = attMgmt.addAttendee("Erika", null, Role.SCRIBE, null);

		assertEquals("", att.getContact());
	}

	// R2: ohne Rolle darf kein Teilnehmer angelegt werden
	@Test
	public void rolleNullWirdAbgelehnt() {
		assertThrows(IllegalArgumentException.class, () -> attMgmt.addAttendee("Erika", "", null, null));
	}

	// B2: derselbe Teilnehmer (Name, Kontakt, Rolle gleich) wird nicht doppelt
	// angelegt
	@Test
	public void doppelterTeilnehmerWirdNichtHinzugefuegt() {
		attMgmt.addAttendee("Erika", "erika@test.de", Role.REVIEWER, null);
		Attendee zweiter = attMgmt.addAttendee("Erika", "erika@test.de", Role.REVIEWER, null);

		assertNull(zweiter);
		assertEquals(1, attMgmt.getNumberOfAttendees());
	}

	// B1: neue Teilnehmer bekommen fortlaufende Ids
	@Test
	public void teilnehmerBekommenFortlaufendeIds() {
		Attendee a1 = attMgmt.addAttendee("Anna", "", Role.MODERATOR, null);
		Attendee a2 = attMgmt.addAttendee("Bernd", "", Role.REVIEWER, null);

		assertEquals("1", a1.getId());
		assertEquals("2", a2.getId());
	}

	/*
	 * removeAttendee(): Äquivalenzklassen
	 * - E1: Teilnehmer ist in keinem Protokoll -> wird entfernt
	 * - E2: Teilnehmer steht in einem Protokoll -> bleibt im Review
	 */

	// E1
	@Test
	public void teilnehmerOhneSitzungWirdEntfernt() {
		Attendee att = attMgmt.addAttendee("Anna", "", Role.REVIEWER, null);

		assertTrue(attMgmt.isAttendeeRemovable(att));
		attMgmt.removeAttendee(att);

		assertEquals(0, attMgmt.getNumberOfAttendees());
	}

	// E2
	@Test
	public void teilnehmerImProtokollWirdNichtEntfernt() {
		Attendee att = attMgmt.addAttendee("Anna", "", Role.REVIEWER, null);

		Calendar tag = new GregorianCalendar(2030, Calendar.MARCH, 10, 10, 0);
		Meeting meet = Application.getInstance().getMeetingMgmt().addMeeting(tag, tag, tag, "Raum 1");
		ProtocolManagement protMgmt = Application.getInstance().getProtocolMgmt();
		Protocol prot = protMgmt.setProtocol(tag, tag, tag, "Raum 1", meet);
		protMgmt.addAttendee(att, null, prot);

		assertFalse(attMgmt.isAttendeeRemovable(att));
		attMgmt.removeAttendee(att);

		assertEquals(1, attMgmt.getNumberOfAttendees());
	}

	/*
	 * editAttendee(alt, neu): Äquivalenzklassen
	 * - D1: alter Teilnehmer ist im Review, neue Daten gültig -> true
	 * - D2: alter Teilnehmer ist nicht im Review -> false
	 * - D3: neue Daten ungültig (leerer Name) -> IllegalArgumentException
	 */

	// D1: Name wird geändert, die Id bleibt gleich
	@Test
	public void teilnehmerBearbeiten() {
		Attendee alt = attMgmt.addAttendee("Anna", "", Role.REVIEWER, null);

		Attendee neu = new Attendee();
		neu.setName("Anna Schmidt");
		neu.setContact("anna@test.de");
		neu.setRole(Role.REVIEWER);

		assertTrue(attMgmt.editAttendee(alt, neu));
		assertEquals("Anna Schmidt", attMgmt.getAttendees().get(0).getName());
		assertEquals(alt.getId(), neu.getId());
	}

	// D2
	@Test
	public void unbekanntenTeilnehmerBearbeiten() {
		Attendee unbekannt = new Attendee();
		unbekannt.setName("Gibt es nicht");
		unbekannt.setContact("");
		unbekannt.setRole(Role.AUTHOR);

		Attendee neu = new Attendee();
		neu.setName("Neu");
		neu.setRole(Role.AUTHOR);

		assertFalse(attMgmt.editAttendee(unbekannt, neu));
		assertEquals(0, attMgmt.getNumberOfAttendees());
	}

	// D3
	@Test
	public void bearbeitenMitLeeremNamenWirdAbgelehnt() {
		Attendee alt = attMgmt.addAttendee("Anna", "", Role.REVIEWER, null);

		Attendee neu = new Attendee();
		neu.setName(" ");
		neu.setRole(Role.REVIEWER);

		assertThrows(IllegalArgumentException.class, () -> attMgmt.editAttendee(alt, neu));
		assertEquals("Anna", attMgmt.getAttendees().get(0).getName());
	}
}
