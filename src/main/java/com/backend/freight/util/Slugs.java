package com.backend.freight.util;

import java.text.Normalizer;
import java.util.Locale;

public final class Slugs {

	private Slugs() {
	}

	// Converte um texto num slug (sem acentos, minúsculas, hífens)
	public static String slugify(String text) {
		if (text == null) {
			return "pedido";
		}
		String s = Normalizer.normalize(text, Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "")
				.toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9]+", "-")
				.replaceAll("^-+|-+$", "");
		if (s.length() > 100) {
			s = s.substring(0, 100).replaceAll("-+$", "");
		}
		return s.isEmpty() ? "pedido" : s;
	}
}
