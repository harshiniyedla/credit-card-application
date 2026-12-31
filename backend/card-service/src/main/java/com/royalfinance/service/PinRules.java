package com.royalfinance.service;

/** Refuses PINs that are easy to guess. */
public final class PinRules {

	private PinRules() {
	}

	/** Four digits, not all the same (1111), and not a run (1234 or 4321). */
	public static boolean isStrong(String pin) {
		if (!pin.matches("[0-9]{4}")) {
			return false;
		}
		int step = pin.charAt(1) - pin.charAt(0);
		boolean sameStep = pin.charAt(2) - pin.charAt(1) == step && pin.charAt(3) - pin.charAt(2) == step;
		return !(sameStep && Math.abs(step) <= 1);
	}
}
