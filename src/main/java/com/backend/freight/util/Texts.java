package com.backend.freight.util;

import java.util.Locale;

public final class Texts {

	private Texts() {
	}

	// Normaliza o email para guardar e comparar
	public static String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}
}
