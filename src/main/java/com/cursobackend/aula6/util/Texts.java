package com.cursobackend.aula6.util;

import java.util.Locale;

public final class Texts {

    private Texts() {
    }

    // Corta um texto para meta description sem partir palavras
    public static String excerpt(String text, int max) {
        if (text == null) {
            return "";
        }
        String clean = text.replaceAll("\\s+", " ").trim();
        if (clean.length() <= max) {
            return clean;
        }
        int cut = clean.lastIndexOf(' ', max - 1);
        if (cut < max / 2) {
            cut = max - 1;
        }
        return clean.substring(0, cut).trim() + "…";
    }

    // Texto de pesquisa seguro para LIKE (remove curingas e limita o tamanho)
    public static String searchTerm(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.replaceAll("[%_\\\\]", " ").replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);
        return s.length() > 80 ? s.substring(0, 80) : s;
    }

    // Normaliza o email para guardar e comparar
    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    // Escapa texto para XML (sitemap)
    public static String xml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
