package com.royalfinance.validation;

import java.util.Locale;

/** Tidies what people type before it is checked, so "+1 (202) 555-0142" is accepted. */
public final class InputCleaner {

	private InputCleaner() {
	}

	/** Removes spaces at the ends and repeated spaces in the middle. */
	public static String text(String value) {
		return value == null ? null : value.strip().replaceAll("\\s+", " ");
	}

	/** Removes spaces, dots, brackets and hyphens from a phone number. */
	public static String phone(String value) {
		return value == null ? null : value.replaceAll("[\\s().-]", "");
	}

	/** Removes spaces and hyphens and uses capital letters, so the same document always looks the same. */
	public static String documentNumber(String value) {
		return value == null ? null : value.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
	}
}
