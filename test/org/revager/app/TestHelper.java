package org.revager.app;

import java.io.File;

import org.revager.app.model.ApplicationData;
import org.revager.app.model.Data;
import org.revager.app.model.DataException;

/**
 * Hilfsklasse für die Tests.
 *
 * RevAger legt seine Anwendungsdaten (Datenbank, Anhänge) normalerweise im
 * Home-Verzeichnis ab. Damit die Tests meine echten Daten nicht verändern, wird
 * hier vor dem ersten Test ein eigener Ordner im Temp-Verzeichnis eingestellt.
 */
public class TestHelper {

	private static boolean initialisiert = false;

	/**
	 * Legt ein neues, leeres Review an. Wird in jedem Test im @BeforeEach
	 * aufgerufen, damit jeder Test mit dem gleichen Anfangszustand startet.
	 */
	public static void neuesReview() {
		if (!initialisiert) {
			File ordner = new File(System.getProperty("java.io.tmpdir"), "revager-test");
			ordner.mkdirs();

			/*
			 * Muss passieren, bevor Application.getInstance() das erste Mal
			 * aufgerufen wird, weil ApplicationControl den Pfad in statischen
			 * Variablen speichert.
			 */
			ApplicationData appData = Data.getInstance().getAppData();
			appData.setCustomAppDataDirectory(ordner.getAbsolutePath());

			try {
				appData.initialize();
			} catch (DataException e) {
				throw new RuntimeException("Testdatenbank konnte nicht angelegt werden", e);
			}

			initialisiert = true;
		}

		Application.getInstance().getApplicationCtl().newReview();
	}
}
