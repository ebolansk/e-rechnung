// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.kunde;

import io.github.ebolansk.erechnung.model.Party;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

/** Erkennt den Kunden einer Rechnung: Kundennummer, dann USt-IdNr., dann Name und PLZ. Im Zweifel kein Treffer. */
public final class KundenMatcher {
    /** {@code warning} erklärt, warum ein naheliegender Kunde nicht übernommen wurde (sonst leer). */
    public record Match(Optional<Kunde> kunde, String warning) {
    }

    private KundenMatcher() {
    }

    public static Match match(List<Kunde> kunden, String kundennummer, Party buyer) {
        String number = key(kundennummer);
        String vat = key(buyer.vatId());
        String name = key(buyer.name());
        List<Kunde> byNumber = find(kunden, k -> !number.isEmpty() && key(k.kundennummer()).equals(number));
        if (byNumber.size() == 1) {
            Kunde k = byNumber.get(0);
            boolean otherVat = differ(vat, key(k.vatId()));
            boolean otherName = !name.isEmpty() && !name.contains(key(k.name())) && !key(k.name()).contains(name);
            return otherVat || otherName
                ? new Match(Optional.empty(), "Die Kundennummer " + kundennummer + " gehört zu „" + k.name() + "“, aber "
                    + (otherVat ? "die USt-IdNr." : "der Name") + " weicht ab. Es wurde nichts übernommen.")
                : new Match(Optional.of(k), "");
        }
        List<Kunde> found = find(kunden, k -> !vat.isEmpty() && key(k.vatId()).equals(vat));
        if (found.isEmpty()) {
            found = find(kunden, k -> !name.isEmpty() && key(k.name()).equals(name)
                && !buyer.zip().isBlank() && k.zip().equals(buyer.zip()) && !differ(vat, key(k.vatId())));
        }
        // Eine abweichende Kundennummer auf der Rechnung spricht gegen den Treffer.
        found = find(found, k -> !differ(number, key(k.kundennummer())));
        if (found.size() > 1) {
            return new Match(Optional.empty(), "Mehrere Kunden passen, bitte selbst wählen.");
        }
        return new Match(found.stream().findFirst(), "");
    }

    private static List<Kunde> find(List<Kunde> kunden, Predicate<Kunde> p) {
        return kunden.stream().filter(p).toList();
    }

    private static boolean differ(String a, String b) {
        return !a.isEmpty() && !b.isEmpty() && !a.equals(b);
    }

    private static String key(String s) {
        return s == null ? "" : s.toLowerCase(Locale.GERMAN).replaceAll("[^\\p{L}\\p{N}]", "");
    }
}
