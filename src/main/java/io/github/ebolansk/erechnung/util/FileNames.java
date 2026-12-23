// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

public final class FileNames {
    private static final int MAX_LENGTH = 80;
    private static final Set<String> RESERVED = Set.of("CON", "PRN", "AUX", "NUL",
        "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
        "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9");

    private FileNames() {
    }

    /**
     * Name, unter dem das Original im Archiv liegt: wie beim Import, auch mit Umlauten und Leerzeichen. Ersetzt wird nur, was
     * Windows nicht erlaubt; lange Namen werden wegen der Pfadlänge gekürzt.
     */
    public static String original(String raw) {
        String s = Normalizer.normalize(raw == null ? "" : raw, Normalizer.Form.NFC).replaceAll("[<>:\"/\\\\|?*\\p{Cntrl}]", "_");
        String ext = s.toLowerCase(Locale.ROOT).endsWith(".pdf") ? s.substring(s.length() - 4) : ".pdf";
        String stem = s.toLowerCase(Locale.ROOT).endsWith(".pdf") ? s.substring(0, s.length() - 4) : s;
        stem = stem.replaceAll("^[ .]+", "");
        if (stem.length() > MAX_LENGTH) {
            stem = stem.substring(0, Character.isHighSurrogate(stem.charAt(MAX_LENGTH - 1)) ? MAX_LENGTH - 1 : MAX_LENGTH);
        }
        stem = stem.replaceAll("[ .]+$", "");
        if (stem.isEmpty()) {
            stem = "rechnung";
        }
        int dot = stem.indexOf('.');
        String base = dot >= 0 ? stem.substring(0, dot) : stem;
        if (RESERVED.contains(base.strip().toUpperCase(Locale.ROOT))) {
            stem = base + "_" + (dot >= 0 ? stem.substring(dot) : "");
        }
        return stem + ext;
    }

    /** Name der E-Rechnung neben dem Original: gleicher Name, anderes Suffix ({@code _xrechnung.xml}, {@code _zugferd.pdf}). */
    public static String beside(String originalName, String suffix) {
        String o = original(originalName);
        return o.substring(0, o.length() - 4) + suffix;
    }

    /** Liefert ein einzelnes, auf Windows und Linux gültiges Pfadsegment. */
    public static String sanitize(String raw) {
        if (raw == null) {
            return "_";
        }
        String s = raw.replace("ä", "ae").replace("ö", "oe").replace("ü", "ue")
            .replace("Ä", "Ae").replace("Ö", "Oe").replace("Ü", "Ue").replace("ß", "ss");
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        s = s.replaceAll("[^A-Za-z0-9 ._\\-]", "_");
        s = s.replaceAll("^[ .]+", "").replaceAll("[ .]+$", "");
        if (s.isEmpty()) {
            return "_";
        }
        if (s.length() > MAX_LENGTH) {
            s = s.substring(0, MAX_LENGTH).replaceAll("[ .]+$", "");
        }
        int dot = s.indexOf('.');
        String base = dot >= 0 ? s.substring(0, dot) : s;
        if (RESERVED.contains(base.toUpperCase(Locale.ROOT))) {
            s = base + "_" + (dot >= 0 ? s.substring(dot) : "");
        }
        return s.isEmpty() ? "_" : s;
    }
}
