package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.comparators.MeetingComparator;
import org.revager.app.model.schema.Finding;
import org.revager.app.model.schema.Meeting;
import org.revager.app.model.schema.Protocol;

/**
 * Aufgabe 6: Zufallsbasierter Test.
 *
 * In einer Schleife werden 1000 Sitzungen mit Protokoll in einem Review
 * angelegt. Jede Sitzung bekommt zufällig 5 bis 200 Befunde. Auch Datum,
 * Uhrzeit, Dauer, Ort, Beschreibung, Schweregrad und Referenzen werden zufällig,
 * aber innerhalb sinnvoller Grenzen erzeugt.
 *
 * Danach wird geprüft, ob die Datenstrukturen plausible Größen und plausible
 * Werte haben und ob alles schnell genug geht.
 *
 * Der Startwert (Seed) steht in jeder Fehlermeldung. Wenn der Test einmal
 * fehlschlägt, kann man den Seed in setUp() fest eintragen und bekommt genau
 * dieselben Zufallsdaten noch einmal.
 */
public class ZufallsTest {

	private static final int ANZAHL_SITZUNGEN = 1000;
	private static final int MIN_BEFUNDE = 5;
	private static final int MAX_BEFUNDE = 200;
	private static final int MAX_REFERENZEN = 3;

	private static final String[] ORTE = { "Raum 1.01", "Raum 2.14", "Konferenzraum", "Büro", "Online" };
	private static final String[] WOERTER = { "Variable", "Methode", "Klasse", "Kommentar", "Schleife", "Bedingung",
			"Rückgabewert", "Parameter", "ist", "wird", "falsch", "nicht", "unklar", "doppelt", "benannt", "geprüft",
			"verwendet", "fehlt", "zu", "lang" };

	private MeetingManagement meetMgmt;
	private ProtocolManagement protMgmt;
	private FindingManagement findMgmt;
	private SeverityManagement sevMgmt;
	private ReviewManagement revMgmt;

	private long seed;
	private Random zufall;
	private String meldung;

	@BeforeEach
	public void setUp() {
		TestHelper.neuesReview();
		meetMgmt = Application.getInstance().getMeetingMgmt();
		protMgmt = Application.getInstance().getProtocolMgmt();
		findMgmt = Application.getInstance().getFindingMgmt();
		sevMgmt = Application.getInstance().getSeverityMgmt();
		revMgmt = Application.getInstance().getReviewMgmt();

		seed = System.currentTimeMillis();
		zufall = new Random(seed);
		meldung = "Seed " + seed;
	}

	// Zufallszahl von min bis max (beide Grenzen inklusive)
	private int zahl(int min, int max) {
		return min + zufall.nextInt(max - min + 1);
	}

	// Beschreibung aus 3 bis 10 zufälligen Wörtern
	private String zufallsBeschreibung() {
		String text = "";
		int anzahl = zahl(3, 10);
		for (int i = 0; i < anzahl; i++) {
			text = text + WOERTER[zufall.nextInt(WOERTER.length)] + " ";
		}
		return text.trim();
	}

	/*
	 * Legt die 1000 Sitzungen an. In der Map wird für jede Sitzung gespeichert,
	 * wie viele Befunde sie bekommen hat (Soll-Wert für die Prüfung danach).
	 */
	private void sitzungenErzeugen(Map<Meeting, Integer> sollAnzahl) {
		List<String> schweregrade = sevMgmt.getSeverities();

		for (int i = 0; i < ANZAHL_SITZUNGEN; i++) {
			// Datum: irgendein Tag in den Jahren 2030 und 2031
			Calendar datum = new GregorianCalendar(2030, Calendar.JANUARY, 1);
			datum.add(Calendar.DAY_OF_YEAR, zahl(0, 729));

			// Beginn zwischen 8:00 und 17:45 Uhr im Viertelstundentakt (wie im Dialog)
			Calendar beginn = (Calendar) datum.clone();
			beginn.set(Calendar.HOUR_OF_DAY, zahl(8, 17));
			beginn.set(Calendar.MINUTE, zahl(0, 3) * 15);

			// Dauer 15 Minuten bis 4 Stunden
			Calendar ende = (Calendar) beginn.clone();
			ende.add(Calendar.MINUTE, zahl(1, 16) * 15);

			String ort = ORTE[zufall.nextInt(ORTE.length)];
			Meeting meet = meetMgmt.addMeeting(datum, beginn, ende, ort);
			Protocol prot = protMgmt.setProtocol(datum, beginn, ende, ort, meet);

			int anzahl = zahl(MIN_BEFUNDE, MAX_BEFUNDE);
			for (int j = 0; j < anzahl; j++) {
				String schweregrad = schweregrade.get(zufall.nextInt(schweregrade.size()));
				Finding f = findMgmt.addFinding(zufallsBeschreibung(), schweregrad, prot);

				// 0 bis 3 Referenzen, z. B. "Datei12.java, Zeile 345"
				int refs = zahl(0, MAX_REFERENZEN);
				for (int k = 0; k < refs; k++) {
					findMgmt.addReference("Datei" + zahl(1, 50) + ".java, Zeile " + zahl(1, 500), f);
				}
			}

			sollAnzahl.put(meet, anzahl);
		}
	}

	@Test
	public void tausendSitzungenMitZufaelligenBefunden() {
		Map<Meeting, Integer> sollAnzahl = new HashMap<Meeting, Integer>();

		/*
		 * Performance 1: Das Anlegen von 1000 Sitzungen mit zusammen ca. 100.000
		 * Befunden darf höchstens 1 Sekunde dauern (gemessen ca. 150-200 ms).
		 */
		long start = System.currentTimeMillis();
		assertTimeout(Duration.ofSeconds(1), () -> sitzungenErzeugen(sollAnzahl), meldung);
		long dauer = System.currentTimeMillis() - start;

		int summe = 0;
		for (int anzahl : sollAnzahl.values()) {
			summe = summe + anzahl;
		}
		System.out.println(meldung + ": " + summe + " Befunde in " + dauer + " ms angelegt");

		/*
		 * Performance 2: Abfragen über das ganze Review dürfen jeweils höchstens
		 * 100 ms dauern.
		 */
		start = System.currentTimeMillis();
		int anzahlSitzungen = assertTimeout(Duration.ofMillis(100), () -> revMgmt.getNumberOfMeetings(), meldung);
		int anzahlBefunde = assertTimeout(Duration.ofMillis(100), () -> revMgmt.getNumberOfFindings(), meldung);
		int letzteNummer = assertTimeout(Duration.ofMillis(100), () -> findMgmt.getLastId(), meldung);
		List<Protocol> protokolle = assertTimeout(Duration.ofMillis(100), () -> protMgmt.getProtocolsWithFindings(),
				meldung);
		System.out.println(meldung + ": Abfragen zusammen in " + (System.currentTimeMillis() - start) + " ms");

		// Plausible Größen
		assertEquals(ANZAHL_SITZUNGEN, sollAnzahl.size(), meldung);
		assertEquals(ANZAHL_SITZUNGEN, anzahlSitzungen, meldung);
		assertEquals(ANZAHL_SITZUNGEN, protokolle.size(), meldung);
		assertTrue(summe >= ANZAHL_SITZUNGEN * MIN_BEFUNDE && summe <= ANZAHL_SITZUNGEN * MAX_BEFUNDE, meldung);
		assertEquals(summe, anzahlBefunde, meldung);
		assertEquals(summe, letzteNummer, meldung);

		/*
		 * Performance 3: Alle Sitzungen und Befunde einmal durchgehen und auf
		 * plausible Werte prüfen darf höchstens 100 ms dauern.
		 */
		final int gesamt = summe;
		start = System.currentTimeMillis();
		assertTimeout(Duration.ofMillis(100), () -> wertePruefen(sollAnzahl, gesamt), meldung);
		System.out.println(meldung + ": alle Werte geprüft in " + (System.currentTimeMillis() - start) + " ms");
	}

	/*
	 * Prüft jede Sitzung und jeden Befund auf plausible Werte.
	 */
	private void wertePruefen(Map<Meeting, Integer> sollAnzahl, int gesamt) {
		MeetingComparator comp = Application.getInstance().getMeetingComp();

		// merkt sich, welche Befundnummern schon vorgekommen sind
		boolean[] nummerVergeben = new boolean[gesamt + 1];
		Meeting vorher = null;

		for (Meeting meet : meetMgmt.getMeetings()) {
			Protocol prot = meet.getProtocol();
			assertNotNull(prot, meldung);

			// Anzahl Befunde wie erzeugt und im Bereich 5-200
			int anzahl = findMgmt.getNumberOfFindings(prot);
			assertEquals(sollAnzahl.get(meet), anzahl, meldung);
			assertTrue(anzahl >= MIN_BEFUNDE && anzahl <= MAX_BEFUNDE, meldung);

			// Sitzungen sind nach Datum und Beginn sortiert
			if (vorher != null) {
				assertTrue(comp.compare(vorher, meet) <= 0, meldung);
			}
			vorher = meet;

			// Datum 2030/2031, Dauer 15 Minuten bis 4 Stunden, bekannter Ort
			int jahr = meet.getPlannedDate().get(Calendar.YEAR);
			long minuten = (meet.getPlannedEnd().getTimeInMillis() - meet.getPlannedStart().getTimeInMillis()) / 60000;
			assertTrue(jahr == 2030 || jahr == 2031, meldung);
			assertTrue(minuten >= 15 && minuten <= 240, meldung);
			assertTrue(Arrays.asList(ORTE).contains(meet.getPlannedLocation()), meldung);

			for (Finding f : prot.getFindings()) {
				// Nummer zwischen 1 und Anzahl aller Befunde und nicht doppelt.
				// Daraus folgt auch, dass jede Nummer genau einmal vergeben ist.
				int nr = f.getId();
				assertTrue(nr >= 1 && nr <= gesamt, meldung + ", Nummer " + nr);
				assertFalse(nummerVergeben[nr], meldung + ", Nummer doppelt: " + nr);
				nummerVergeben[nr] = true;

				// Beschreibung vorhanden, Schweregrad gültig, höchstens 3 Referenzen
				assertFalse(findMgmt.isFindingNotComplete(f), meldung + ", Befund " + nr);
				assertTrue(sevMgmt.isSeverity(findMgmt.getLocalizedSeverity(f)), meldung + ", Befund " + nr);
				assertTrue(f.getReferences().size() <= MAX_REFERENZEN, meldung + ", Befund " + nr);
			}
		}
	}
}
