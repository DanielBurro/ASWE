package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.GregorianCalendar;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.model.schema.Attendee;
import org.revager.app.model.schema.AttendeeReference;
import org.revager.app.model.schema.Meeting;
import org.revager.app.model.schema.Protocol;
import org.revager.app.model.schema.Role;

/**
 * Tests für die Klasse ProtocolManagement, vor allem für das Eintragen von
 * Teilnehmern ins Protokoll.
 *
 * Anfangszustand jedes Tests: neues Review mit einer Sitzung, einem leeren
 * Protokoll und dem Teilnehmer "Anna".
 *
 * Äquivalenzklassen für addAttendee(teilnehmer, vorbereitungszeit, protokoll):
 *
 * Vorbereitungszeit:
 * - V1 gültig: positiv (z. B. 1 Stunde) -> wird eingetragen
 * - V2 gültig: 0 (Grenzwert) -> wird eingetragen
 * - V3 gültig: null (unbekannt) -> wird eingetragen
 * - V4 ungültig: negativ -> IllegalArgumentException
 *
 * Teilnehmer:
 * - T1 gültig: gehört zum Review -> wird eingetragen
 * - T2 ungültig: gehört nicht zum Review -> IllegalArgumentException
 * - T3 ungültig: null -> NullPointerException
 * - T4: steht schon im Protokoll -> wird nicht doppelt eingetragen
 *
 * Protokoll:
 * - P1 ungültig: null -> NullPointerException
 */
public class ProtocolManagementTest {

	private ProtocolManagement protMgmt;
	private Protocol prot;
	private Attendee anna;

	@BeforeEach
	public void setUp() {
		TestHelper.neuesReview();
		protMgmt = Application.getInstance().getProtocolMgmt();

		Calendar tag = new GregorianCalendar(2030, Calendar.MARCH, 10, 10, 0);
		Meeting meet = Application.getInstance().getMeetingMgmt().addMeeting(tag, tag, tag, "Raum 1");
		prot = protMgmt.setProtocol(tag, tag, tag, "Raum 1", meet);

		anna = Application.getInstance().getAttendeeMgmt().addAttendee("Anna", "", Role.REVIEWER, null);
	}

	// Hilfsmethode: erstellt eine Dauer aus einem Text wie "PT1H" (1 Stunde)
	private Duration dauer(String text) throws Exception {
		return DatatypeFactory.newInstance().newDuration(text);
	}

	// V1, T1: normaler Fall
	@Test
	public void teilnehmerMitVorbereitungszeitEintragen() throws Exception {
		protMgmt.addAttendee(anna, dauer("PT1H"), prot);

		assertEquals(1, protMgmt.getAttendees(prot).size());
		assertEquals(dauer("PT1H"), protMgmt.getAttendeePrepTime(anna, prot));
	}

	// V2: Grenzwert, keine Vorbereitung
	@Test
	public void vorbereitungszeitNullStundenIstErlaubt() throws Exception {
		protMgmt.addAttendee(anna, dauer("PT0S"), prot);

		assertEquals(1, protMgmt.getAttendees(prot).size());
	}

	// V3: Vorbereitungszeit ist nicht bekannt
	@Test
	public void vorbereitungszeitUnbekanntIstErlaubt() {
		protMgmt.addAttendee(anna, null, prot);

		assertEquals(1, protMgmt.getAttendees(prot).size());
		assertNull(protMgmt.getAttendeePrepTime(anna, prot));
	}

	// V4: negative Zeit ergibt keinen Sinn
	@Test
	public void negativeVorbereitungszeitWirdAbgelehnt() throws Exception {
		Duration negativ = dauer("-PT1H");

		assertThrows(IllegalArgumentException.class, () -> protMgmt.addAttendee(anna, negativ, prot));
		assertEquals(0, protMgmt.getAttendees(prot).size());
	}

	// T2: Teilnehmer wurde nie zum Review hinzugefügt
	@Test
	public void fremderTeilnehmerWirdAbgelehnt() {
		Attendee fremd = new Attendee();
		fremd.setId("77");
		fremd.setName("Fremd");
		fremd.setRole(Role.REVIEWER);

		assertThrows(IllegalArgumentException.class, () -> protMgmt.addAttendee(fremd, null, prot));
		assertEquals(0, protMgmt.getAttendees(prot).size());
	}

	// T3 und P1: null-Werte
	@Test
	public void nullWerteWerdenAbgelehnt() {
		assertThrows(NullPointerException.class, () -> protMgmt.addAttendee(null, null, prot));
		assertThrows(NullPointerException.class, () -> protMgmt.addAttendee(anna, null, null));
	}

	// T4: zweimal eintragen ergibt nur einen Eintrag
	@Test
	public void teilnehmerWirdNichtDoppeltEingetragen() {
		protMgmt.addAttendee(anna, null, prot);
		protMgmt.addAttendee(anna, null, prot);

		assertEquals(1, protMgmt.getAttendees(prot).size());
	}

	/*
	 * getAttendees(protokoll): Äquivalenzklassen für die Referenzen im
	 * Protokoll (kommen aus der gespeicherten Datei)
	 * - F1: Referenz auf vorhandenen Teilnehmer -> in der Liste
	 * - F2: Id ist keine Zahl -> wird übersprungen
	 * - F3: Id gibt es nicht -> wird übersprungen
	 */
	@Test
	public void kaputteReferenzenWerdenUebersprungen() {
		protMgmt.addAttendee(anna, null, prot);

		AttendeeReference keineZahl = new AttendeeReference();
		keineZahl.setAttendee("abc");
		prot.getAttendeeReferences().add(keineZahl);

		AttendeeReference unbekannt = new AttendeeReference();
		unbekannt.setAttendee("99");
		prot.getAttendeeReferences().add(unbekannt);

		assertEquals(1, protMgmt.getAttendees(prot).size());
		assertTrue(protMgmt.getAttendees(prot).contains(anna));
	}

	// Teilnehmer wieder aus dem Protokoll entfernen
	@Test
	public void teilnehmerAusProtokollEntfernen() {
		protMgmt.addAttendee(anna, null, prot);

		protMgmt.removeAttendee(anna, prot);

		assertEquals(0, protMgmt.getAttendees(prot).size());
	}

	/*
	 * Ab hier: Testfälle aus Aufgabe 5 (Glass-Box-Test). Diese Methoden wurden
	 * von den Tests aus Aufgabe 4 noch gar nicht aufgerufen.
	 */

	// Vorbereitungszeit nachträglich ändern. Bernd steht auch im Protokoll,
	// damit die Schleife auch einen Eintrag findet, der nicht passt.
	@Test
	public void vorbereitungszeitAendern() throws Exception {
		Attendee bernd = Application.getInstance().getAttendeeMgmt().addAttendee("Bernd", "", Role.AUTHOR, null);
		protMgmt.addAttendee(anna, null, prot);
		protMgmt.addAttendee(bernd, null, prot);

		protMgmt.setAttendeePrepTime(dauer("PT2H"), anna, prot);

		assertEquals(dauer("PT2H"), protMgmt.getAttendeePrepTime(anna, prot));
		assertNull(protMgmt.getAttendeePrepTime(bernd, prot));
	}

	// Kommentar zum Protokoll setzen und lesen
	@Test
	public void protokollKommentarSetzenUndLesen() {
		protMgmt.setProtocolComment("Sitzung war kurz", prot);

		assertEquals("Sitzung war kurz", protMgmt.getProtocolComment(prot));
	}

	/*
	 * getProtocolsWithFindings(): Zweige der Bedingung
	 * - Sitzung ohne Protokoll -> nicht in der Liste
	 * - Protokoll ohne Befunde -> nicht in der Liste
	 * - Protokoll mit Befund -> in der Liste
	 */
	@Test
	public void nurProtokolleMitBefundenWerdenGeliefert() {
		Calendar tag2 = new GregorianCalendar(2030, Calendar.MARCH, 11, 10, 0);
		Calendar tag3 = new GregorianCalendar(2030, Calendar.MARCH, 12, 10, 0);
		Meeting meet2 = Application.getInstance().getMeetingMgmt().addMeeting(tag2, tag2, tag2, "Raum 2");
		Protocol prot2 = protMgmt.setProtocol(tag2, tag2, tag2, "Raum 2", meet2);
		Application.getInstance().getMeetingMgmt().addMeeting(tag3, tag3, tag3, "Raum 3");

		Application.getInstance().getFindingMgmt().addFinding("Fehler", "Main error", prot2);

		assertEquals(1, protMgmt.getProtocolsWithFindings().size());
		assertTrue(protMgmt.getProtocolsWithFindings().contains(prot2));
	}

	/*
	 * getMeeting(protokoll):
	 * - Protokoll gehört zu einer Sitzung -> diese Sitzung
	 * - Protokoll gehört zu keiner Sitzung -> null
	 */
	@Test
	public void sitzungZumProtokollFinden() {
		Calendar tag2 = new GregorianCalendar(2030, Calendar.MARCH, 11, 10, 0);
		// zweite Sitzung ohne Protokoll, damit auch dieser Zweig vorkommt
		Application.getInstance().getMeetingMgmt().addMeeting(tag2, tag2, tag2, "Raum 2");
		Meeting meet = Application.getInstance().getMeetingMgmt().getMeetings().get(0);

		assertEquals(meet, protMgmt.getMeeting(prot));
		assertEquals(prot, protMgmt.getProtocol(meet));
		assertNull(protMgmt.getMeeting(new Protocol()));
	}

	// Protokoll wieder von der Sitzung entfernen
	@Test
	public void protokollEntfernen() {
		Meeting meet = protMgmt.getMeeting(prot);

		protMgmt.clearProtocol(meet);

		assertNull(protMgmt.getProtocol(meet));
	}
}
