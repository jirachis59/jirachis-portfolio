package com.jirachis.portfolio.common;

import java.text.Normalizer;
import java.util.Locale;

public final class SlugGenerator {

	private SlugGenerator() {
	}

	public static String from(String value) {
		String normalized = Normalizer.normalize(value, Normalizer.Form.NFKD)
			.replaceAll("\\p{M}+", "")
			.toLowerCase(Locale.ROOT)
			.replaceAll("[^a-z0-9]+", "-")
			.replaceAll("(^-|-$)", "");
		if (normalized.isBlank()) {
			throw new IllegalArgumentException("A slug could not be generated from the supplied value.");
		}
		return normalized;
	}
}
