// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ArchiveFileNamesTest {
    @Test
    void keepsTheOriginalNameAndOnlyReplacesWhatWindowsForbids() {
        assertThat(FileNames.original("Rechnung Müller März.PDF")).isEqualTo("Rechnung Müller März.PDF");
        assertThat(FileNames.original("../a:b?.pdf")).isEqualTo("_a_b_.pdf");
        assertThat(FileNames.original("CON.pdf")).isEqualTo("CON_.pdf");
        assertThat(FileNames.original(".pdf")).isEqualTo("rechnung.pdf");
        assertThat(FileNames.original("x".repeat(200) + ".pdf")).hasSize(84);
        assertThat(FileNames.beside("Rechnung März.pdf", "_zugferd.pdf")).isEqualTo("Rechnung März_zugferd.pdf");
    }
}
