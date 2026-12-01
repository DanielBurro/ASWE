package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.GregorianCalendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.model.schema.Meeting;

/**
 * Tests für die Klasse MeetingManagement (Sitzungen verwalten).
 *
 * Anfangszustand jedes Tests: neues, leeres Review.
 *
 * Äquivalenzklassen für addMeeting(datum, beginn, ende, ort):
 * - G1 gültig: Ende nach dem Beginn -> wird hinzugefügt
 * - G2 gültig: Ende gleich Beginn (Grenzwert) -> wird hinzugefügt
 * - U1 ungültig: Ende vor dem Beginn (Grenzwert: 1 Minute) ->
 * IllegalArgumentException
 * - U2 ungültig: Datum, Beginn oder Ende fehlt -> IllegalArgumentException
 * - U3 ungültig: Sitzung ist null -> NullPointerException
 */
public class MeetingManagementTest {

	private MeetingManagement meetMgmt;

	@BeforeEach
	public void setUp() {
		TestHelper.neuesReview();
		meetMgmt = Application.getInstance().getMeetingMgmt();
	}

	// Hilfsmethode: Uhrzeit an einem festen Tag (10.03.2030)
	private Calendar zeit(int stunde, int minute) {
		return new GregorianCalendar(2030, Calendar.MARCH, 10, stunde, minute);
	}

	// Ein neues Review hat keine Sitzungen. Die interne Dummy-Sitzung darf nicht
	// mitgezählt werden.
	@Test
	public void neuesReviewHatKeineSitzungen() {
		assertEquals(0, meetMgmt.getMeetings().size());
	}

	// G1
	@Test
	public void sitzungMitEndeNachBeginnWirdHinzugefuegt() {
		Meeting m = meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		assertEquals(1, meetMgmt.getMeetings().size());
		assertSame(m, meetMgmt.getMeetings().get(0));
		// ein fehlender Kommentar wird mit "" vorbelegt
		assertEquals("", m.getComments());
	}

	// G2: Grenzwert, Ende und Beginn sind gleich
	@Test
	public void sitzungMitEndeGleichBeginnWirdHinzugefuegt() {
		meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(10, 0), "Raum 1");

		assertEquals(1, meetMgmt.getMeetings().size());
	}

	// U1: Grenzwert, Ende liegt eine Minute vor dem Beginn
	@Test
	public void sitzungMitEndeVorBeginnWirdAbgelehnt() {
		assertThrows(IllegalArgumentException.class,
				() -> meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(9, 59), "Raum 1"));
		assertEquals(0, meetMgmt.getMeetings().size());
	}

	// U2: je einer der drei Werte fehlt
	@Test
	public void sitzungOhneDatumOderUhrzeitWirdAbgelehnt() {
		assertThrows(IllegalArgumentException.class,
				() -> meetMgmt.addMeeting(null, zeit(10, 0), zeit(12, 0), "Raum 1"));
		assertThrows(IllegalArgumentException.class,
				() -> meetMgmt.addMeeting(zeit(0, 0), null, zeit(12, 0), "Raum 1"));
		assertThrows(IllegalArgumentException.class,
				() -> meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), null, "Raum 1"));
		assertEquals(0, meetMgmt.getMeetings().size());
	}

	// U3
	@Test
	public void sitzungNullWirdAbgelehnt() {
		assertThrows(NullPointerException.class, () -> meetMgmt.addMeeting((Meeting) null));
	}

	// Sitzungen werden nach Datum sortiert, auch wenn die spätere zuerst
	// angelegt wird
	@Test
	public void sitzungenWerdenNachDatumSortiert() {
		Calendar spaeter = new GregorianCalendar(2030, Calendar.MAY, 1, 10, 0);
		Calendar frueher = new GregorianCalendar(2030, Calendar.APRIL, 1, 10, 0);

		Meeting m2 = meetMgmt.addMeeting(spaeter, spaeter, spaeter, "Raum 2");
		Meeting m1 = meetMgmt.addMeeting(frueher, frueher, frueher, "Raum 1");

		assertSame(m1, meetMgmt.getMeetings().get(0));
		assertSame(m2, meetMgmt.getMeetings().get(1));
	}

	/*
	 * removeMeeting(index): Äquivalenzklassen
	 * - I1 gültig: 0 <= index < Anzahl Sitzungen -> diese Sitzung wird entfernt
	 * - I2 ungültig: index < 0 -> IndexOutOfBoundsException
	 * - I3 ungültig: index >= Anzahl Sitzungen (Grenzwert: index = Anzahl) ->
	 * IndexOutOfBoundsException
	 */

	// I1
	@Test
	public void sitzungMitGueltigemIndexEntfernen() {
		meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		meetMgmt.removeMeeting(0);

		assertEquals(0, meetMgmt.getMeetings().size());
	}

	// I2
	@Test
	public void sitzungMitNegativemIndexEntfernen() {
		meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		assertThrows(IndexOutOfBoundsException.class, () -> meetMgmt.removeMeeting(-1));
		assertEquals(1, meetMgmt.getMeetings().size());
	}

	// I3: Grenzwert, eine Sitzung vorhanden -> Index 1 gibt es nicht
	@Test
	public void sitzungMitZuGrossemIndexEntfernen() {
		meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		assertThrows(IndexOutOfBoundsException.class, () -> meetMgmt.removeMeeting(1));
		assertEquals(1, meetMgmt.getMeetings().size());
	}

	/*
	 * editMeeting(alt, neu): Äquivalenzklassen
	 * - M1: alte Sitzung im Review, neue gültig -> wird ersetzt
	 * - M2: alte Sitzung nicht im Review -> IllegalArgumentException
	 * - M3: neue Sitzung ungültig -> IllegalArgumentException, alte bleibt
	 */

	// M1
	@Test
	public void sitzungBearbeiten() {
		Meeting alt = meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		Meeting neu = new Meeting();
		neu.setPlannedDate(zeit(0, 0));
		neu.setPlannedStart(zeit(14, 0));
		neu.setPlannedEnd(zeit(16, 0));
		neu.setPlannedLocation("Raum 2");

		meetMgmt.editMeeting(alt, neu);

		assertEquals(1, meetMgmt.getMeetings().size());
		assertSame(neu, meetMgmt.getMeetings().get(0));
	}

	// M2
	@Test
	public void unbekannteSitzungBearbeiten() {
		Meeting unbekannt = new Meeting();

		Meeting neu = new Meeting();
		neu.setPlannedDate(zeit(0, 0));
		neu.setPlannedStart(zeit(14, 0));
		neu.setPlannedEnd(zeit(16, 0));

		assertThrows(IllegalArgumentException.class, () -> meetMgmt.editMeeting(unbekannt, neu));
	}

	// M3
	@Test
	public void sitzungMitUngueltigenDatenBearbeiten() {
		Meeting alt = meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		Meeting neu = new Meeting();
		neu.setPlannedDate(zeit(0, 0));
		neu.setPlannedStart(zeit(16, 0));
		neu.setPlannedEnd(zeit(14, 0));

		assertThrows(IllegalArgumentException.class, () -> meetMgmt.editMeeting(alt, neu));
		assertSame(alt, meetMgmt.getMeetings().get(0));
	}

	/*
	 * isMeetingCanceled(): Äquivalenzklassen
	 * - A1: kein Grund gesetzt -> false
	 * - A2: Grund gesetzt -> true
	 */
	@Test
	public void sitzungAbsagen() {
		Meeting m = meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		assertFalse(meetMgmt.isMeetingCanceled(m));

		meetMgmt.setMeetingCanceled("Moderator krank", m);

		assertTrue(meetMgmt.isMeetingCanceled(m));
		assertEquals("Moderator krank", meetMgmt.getMeetingCanceled(m));
	}

	/*
	 * Ab hier: Testfälle aus Aufgabe 5 (Glass-Box-Test). Sie wurden ergänzt,
	 * weil JaCoCo hier noch rote oder gelbe Zeilen angezeigt hat.
	 */

	// addMeeting(): Zweig "Kommentar ist schon gesetzt" -> wird nicht
	// überschrieben
	@Test
	public void vorhandenerKommentarBleibtErhalten() {
		Meeting m = new Meeting();
		m.setPlannedDate(zeit(0, 0));
		m.setPlannedStart(zeit(10, 0));
		m.setPlannedEnd(zeit(12, 0));
		m.setComments("Bitte Laptop mitbringen");

		meetMgmt.addMeeting(m);

		assertEquals("Bitte Laptop mitbringen", m.getComments());
	}

	// addMeeting(): Zweig "Sitzung ist schon im Review" -> nicht doppelt
	@Test
	public void sitzungWirdNichtDoppeltHinzugefuegt() {
		Meeting m = meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		meetMgmt.addMeeting(m);

		assertEquals(1, meetMgmt.getMeetings().size());
	}

	// Kommentar setzen und wieder lesen
	@Test
	public void kommentarSetzenUndLesen() {
		Meeting m = meetMgmt.addMeeting(zeit(0, 0), zeit(10, 0), zeit(12, 0), "Raum 1");

		meetMgmt.setMeetingComment("Neuer Kommentar", m);

		assertEquals("Neuer Kommentar", meetMgmt.getMeetingComment(m));
	}

	/*
	 * getPredecessorMeeting(): die Schleife läuft von der letzten Sitzung nach
	 * vorne. Damit alle Zweige drankommen, braucht man:
	 * - eine Sitzung ohne Protokoll (wird übersprungen)
	 * - eine abgesagte Sitzung (wird übersprungen)
	 * - eine Sitzung mit Protokoll, die nicht vorher war (Vergleich <= 0)
	 * - eine Sitzung mit Protokoll, die vorher war (Vergleich > 0)
	 */
	@Test
	public void vorherigeSitzungFinden() {
		ProtocolManagement protMgmt = Application.getInstance().getProtocolMgmt();
		Calendar tag1 = new GregorianCalendar(2030, Calendar.MARCH, 1, 10, 0);
		Calendar tag2 = new GregorianCalendar(2030, Calendar.MARCH, 2, 10, 0);
		Calendar tag3 = new GregorianCalendar(2030, Calendar.MARCH, 3, 10, 0);
		Calendar tag4 = new GregorianCalendar(2030, Calendar.MARCH, 4, 10, 0);

		Meeting erste = meetMgmt.addMeeting(tag1, tag1, tag1, "Raum 1");
		protMgmt.setProtocol(tag1, tag1, tag1, "Raum 1", erste);

		Meeting abgesagt = meetMgmt.addMeeting(tag2, tag2, tag2, "Raum 1");
		protMgmt.setProtocol(tag2, tag2, tag2, "Raum 1", abgesagt);
		meetMgmt.setMeetingCanceled("abgesagt", abgesagt);

		Meeting dritte = meetMgmt.addMeeting(tag3, tag3, tag3, "Raum 1");
		protMgmt.setProtocol(tag3, tag3, tag3, "Raum 1", dritte);

		// letzte Sitzung hat (noch) kein Protokoll
		meetMgmt.addMeeting(tag4, tag4, tag4, "Raum 1");

		assertSame(erste, meetMgmt.getPredecessorMeeting(dritte));
		// vor der ersten Sitzung gibt es keine -> Schleife läuft ganz durch
		assertEquals(null, meetMgmt.getPredecessorMeeting(erste));
	}
}
