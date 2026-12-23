// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.kunde;

/** Ein Kunde (Rechnungsempfänger) eines Mandanten. {@code id} ist intern, {@code kundennummer} vergibt der Nutzer (optional). */
public record Kunde(String id, String mandantId, String kundennummer, String name, String street, String zip, String city,
                    String country, String vatId, String email, String buyerReference) {
}
