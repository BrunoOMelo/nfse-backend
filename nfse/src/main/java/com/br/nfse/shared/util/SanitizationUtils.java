package com.br.nfse.shared.util;

public final class SanitizationUtils {

	private SanitizationUtils() {}

	public static String trimToNull(String value) {
		if (value == null) return null;
		String v = value.trim();
		return v.isEmpty() ? null : v;
	}

	public static String onlyDigits(String value) {
		if (value == null) return null;
		String digits = value.replaceAll("[^0-9]", "");
		return digits.isEmpty() ? null : digits;
	}

	public static String normalizeKey(String value) {
		if (value == null) return null;
		String v = value.replaceAll("\\s+", "").trim();
		return v.isEmpty() ? null : v;
	}

	public static String upperTrim(String value) {
		String v = trimToNull(value);
		return v == null ? null : v.toUpperCase();
	}
}
