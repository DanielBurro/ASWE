package org.revager.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests für die Hilfsmethoden in AppTools.
 */
public class AppToolsTest {

	/*
	 * cutString(text, max): Äquivalenzklassen für die Länge des Textes
	 * - L1: kürzer als max -> bleibt unverändert
	 * - L2: genau max Zeichen (Grenzwert) -> bleibt unverändert
	 * - L3: länger als max -> wird nach max Zeichen abgeschnitten, "..." dran
	 */

	// L1
	@Test
	public void kurzerTextBleibtGleich() {
		assertEquals("Hallo", AppTools.cutString("Hallo", 10));
	}

	// L2
	@Test
	public void textMitGenauMaxZeichenBleibtGleich() {
		assertEquals("Hallo", AppTools.cutString("Hallo", 5));
	}

	// L3: Grenzwert, ein Zeichen zu lang
	@Test
	public void langerTextWirdAbgeschnitten() {
		assertEquals("Hall...", AppTools.cutString("Hallo", 4));
	}

	/*
	 * getRandomString(): laut Kommentar ein zufälliger Text mit 1 bis 20
	 * Zeichen ohne Ziffern. Die Methode wird benutzt, um Teilnehmer-Ids
	 * umzubenennen, deshalb darf keine Zahl herauskommen. Weil das Ergebnis
	 * zufällig ist, wird sie 1000-mal aufgerufen.
	 */
	@Test
	public void zufallsTextHatRichtigeLaengeUndKeineZiffern() {
		for (int i = 0; i < 1000; i++) {
			String text = AppTools.getRandomString();

			assertTrue(text.length() >= 1 && text.length() <= 20, "falsche Länge: " + text);
			assertFalse(text.matches(".*[0-9].*"), "enthält eine Ziffer: " + text);
		}
	}
}
