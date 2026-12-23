// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.kunde;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.ebolansk.erechnung.extract.RuleBasedExtractor;
import io.github.ebolansk.erechnung.model.Party;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KundenTest {
    private static Kunde kunde(String id, String mandant, String number, String name, String vat) {
        return new Kunde(id, mandant, number, name, "Weg 1", "72764", "Reutlingen", "DE", vat, "a@example.org", "");
    }

    private static Party buyer(String name, String zip, String vat) {
        return new Party(name, "", zip, "", "DE", vat, "", "", "", "");
    }

    @Test
    void storesPerMandantWithUniqueNumberAndAuditsOnlyTheId(@TempDir Path dir) throws Exception {
        List<String> log = new ArrayList<>();
        var store = new KundenStore(dir.resolve("kunden.json"), (action, details) -> {
            log.add(action + details);
            return null;
        });
        Kunde saved = store.save(kunde("", "m1", "K-1", "Beispiel GmbH", ""));
        store.save(kunde("", "m2", "K-1", "Andere GmbH", ""));
        assertThatThrownBy(() -> store.save(kunde("", "m1", "k-1", "Zweite GmbH", ""))).hasMessageContaining("vergeben");
        assertThat(store.ofMandant("m1")).containsExactly(saved);
        store.remove(saved.id());
        assertThat(store.ofMandant("m1")).isEmpty();
        assertThat(String.join(" ", log)).contains("kunde-geloescht", saved.id()).doesNotContain("Beispiel", "example.org");
    }

    @Test
    void matchesByNumberThenVatThenNameAndZipAndRefusesContradictions() {
        Kunde a = kunde("1", "m", "4711", "Beispiel GmbH", "DE111111111");
        Kunde b = kunde("2", "m", "", "Muster AG", "");
        List<Kunde> all = List.of(a, b);
        assertThat(KundenMatcher.match(all, "4711", buyer("Beispiel GmbH", "", "")).kunde()).contains(a);
        assertThat(KundenMatcher.match(all, "", buyer("?", "", "DE111111111")).kunde()).contains(a);
        assertThat(KundenMatcher.match(all, "", buyer("muster ag", "72764", "")).kunde()).contains(b);
        assertThat(KundenMatcher.match(all, "", buyer("muster ag", "10115", "")).kunde()).isEmpty();
        var wrong = KundenMatcher.match(all, "4711", buyer("Fremde KG", "", ""));
        assertThat(wrong.kunde()).isEmpty();
        assertThat(wrong.warning()).contains("Name weicht ab");
        assertThat(KundenMatcher.match(all, "9999", buyer("", "", "DE111111111")).kunde()).isEmpty();
    }

    @Test
    void readsTheCustomerNumberFromTheInvoice() {
        assertThat(RuleBasedExtractor.extract("Kundennummer: K-4711", null).customerNumber()).isEqualTo("K-4711");
        assertThat(RuleBasedExtractor.extract("Kunden-Nr. 10023", null).customerNumber()).isEqualTo("10023");
        assertThat(RuleBasedExtractor.extract("Ihre Kundennummer\nwird nicht genannt", null).customerNumber()).isEmpty();
    }
}
