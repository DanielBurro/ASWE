package org.revager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.revager.app.model.Data;
import org.revager.app.model.schema.Role;
import org.revager.io.ResiIOException;

/**
 * Tests für das Speichern und Laden von Reviews in ApplicationControl.
 *
 * Anfangszustand jedes Tests: neues Review mit Namen "Testreview" und dem
 * Teilnehmer "Anna". Die Dateien landen in einem temporären Ordner, den JUnit
 * nach dem Test wieder löscht (@TempDir).
 *
 * Äquivalenzklassen für den Dateinamen bei storeReview()/loadReview():
 * - E1: endet auf .rev -> wird als ZIP gespeichert
 * - E2: endet auf .xml -> wird als XML gespeichert
 * - E3: ohne Endung -> ".rev" wird angehängt
 * - E4 ungültig: liegt im Ordner der Anwendungsdaten -> ApplicationException
 * 
 * Äquivalenzklassen für den Inhalt der Datei bei loadReview():
 * - I1: gültige Review-Datei (Beispiel aus dem Projekt) -> wird geladen
 * - I2 ungültig: Datei passt nicht zum XML-Schema -> ResiIOException
 * - I3 ungültig: Datei existiert nicht -> ResiIOException
 */
public class ApplicationControlTest {

	// Ordner mit den Beispieldateien, die beim Projekt dabei sind
	private static final String TESTDATEN = "src/org/revager/test/testdata/";

	@TempDir
	File ordner;

	private ApplicationControl appCtl;

	@BeforeEach
	public void setUp() {
		TestHelper.neuesReview();
		appCtl = Application.getInstance().getApplicationCtl();

		Application.getInstance().getReviewMgmt().setReviewName("Testreview");
		Application.getInstance().getAttendeeMgmt().addAttendee("Anna", "anna@test.de", Role.REVIEWER, null);
	}

	// prüft, ob nach dem Laden wieder die Daten aus setUp() da sind
	private void pruefeGeladenesReview() {
		assertEquals("Testreview", Application.getInstance().getReviewMgmt().getReviewName());
		assertEquals(1, Application.getInstance().getAttendeeMgmt().getNumberOfAttendees());
		assertEquals("Anna", Application.getInstance().getAttendeeMgmt().getAttendees().get(0).getName());
	}

	// E1: speichern, neues leeres Review anlegen, wieder laden
	@Test
	public void alsRevSpeichernUndLaden() throws Exception {
		File datei = new File(ordner, "test.rev");

		appCtl.storeReview(datei.getAbsolutePath());
		assertTrue(datei.exists());

		appCtl.newReview();
		assertEquals(0, Application.getInstance().getAttendeeMgmt().getNumberOfAttendees());

		appCtl.loadReview(datei.getAbsolutePath());
		pruefeGeladenesReview();
	}

	// E2
	@Test
	public void alsXmlSpeichernUndLaden() throws Exception {
		File datei = new File(ordner, "test.xml");

		appCtl.storeReview(datei.getAbsolutePath());
		assertTrue(datei.exists());

		appCtl.newReview();
		appCtl.loadReview(datei.getAbsolutePath());
		pruefeGeladenesReview();
	}

	// E3
	@Test
	public void ohneEndungWirdRevAngehaengt() throws Exception {
		File datei = new File(ordner, "test");

		appCtl.storeReview(datei.getAbsolutePath());

		assertTrue(new File(ordner, "test.rev").exists());
	}

	// E4: in den Ordner der Anwendungsdaten darf weder gespeichert noch daraus
	// geladen werden
	@Test
	public void speichernImAnwendungsordnerWirdAbgelehnt() {
		String pfad = Data.getInstance().getAppData().getAppDataPath() + "test.rev";

		assertThrows(ApplicationException.class, () -> appCtl.storeReview(pfad));
		assertThrows(ApplicationException.class, () -> appCtl.loadReview(pfad));
	}

	// I1: Beispieldatei, die beim Projekt dabei ist
	@Test
	public void beispielDateiLaden() throws Exception {
		appCtl.loadReview(TESTDATEN + "Review Example 1.rev");

		assertTrue(Application.getInstance().getAttendeeMgmt().getNumberOfAttendees() > 0);
	}

	// I2: absichtlich fehlerhafte Beispieldatei
	@Test
	public void fehlerhafteDateiWirdAbgelehnt() {
		String pfad = TESTDATEN + "Resi Review Example incorrect.xml";

		assertThrows(ResiIOException.class, () -> appCtl.loadReview(pfad));
	}

	// I3
	@Test
	public void nichtVorhandeneDateiWirdAbgelehnt() {
		String pfad = new File(ordner, "gibtEsNicht.xml").getAbsolutePath();

		assertThrows(ResiIOException.class, () -> appCtl.loadReview(pfad));
	}
}
