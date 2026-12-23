// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.ui;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.ebolansk.erechnung.kunde.Kunde;
import java.util.List;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;

class KundenSectionTest {
    @Test
    void fillsOnlyEmptyFieldsReportsDeviationsAndKeepsStoredValues() {
        JTextField[] f = new JTextField[8];
        for (int i = 0; i < f.length; i++) {
            f[i] = new JTextField();
        }
        f[0].setText("Beispiel GmbH");
        f[1].setText("Neue Straße 2");
        var section = new KundenSection(f);
        section.load("m", List.of(new Kunde("1", "m", "4711", "Beispiel GmbH", "Alter Weg 1", "72764", "Reutlingen", "DE", "",
            "a@example.org", "")), "4711");
        section.update();

        assertThat(f[1].getText()).isEqualTo("Neue Straße 2");
        assertThat(f[6].getText()).isEqualTo("a@example.org");
        assertThat(section.differing()).containsExactly(1);
        assertThat(section.toSave()).isEmpty();

        f[6].setText("");
        section.update();
        section.save.setSelected(true);
        assertThat(section.toSave()).hasValueSatisfying(k -> {
            assertThat(k.street()).isEqualTo("Neue Straße 2");
            assertThat(k.email()).isEqualTo("a@example.org");
        });

        section.choice.setSelectedIndex(0);
        assertThat(f[2].getText()).isEmpty();
        assertThat(f[1].getText()).isEqualTo("Neue Straße 2");
    }
}
