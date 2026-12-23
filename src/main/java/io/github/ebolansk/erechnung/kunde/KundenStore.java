// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.kunde;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.ebolansk.erechnung.audit.AuditTrail;
import io.github.ebolansk.erechnung.util.AtomicFiles;
import io.github.ebolansk.erechnung.util.Json;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Kundenstamm in {@code daten/kunden.json}. Ins Protokoll kommt nur die interne ID, keine Kundendaten. */
public final class KundenStore {
    private final Path file;
    private final AuditTrail audit;

    public KundenStore(Path file, AuditTrail audit) {
        this.file = file;
        this.audit = audit;
    }

    public synchronized List<Kunde> ofMandant(String mandantId) throws IOException {
        return read().stream().filter(k -> k.mandantId().equals(mandantId)).toList();
    }

    /** Legt an (ohne ID) oder ändert. Die Kundennummer ist je Mandant eindeutig. */
    public synchronized Kunde save(Kunde k) throws IOException {
        List<Kunde> all = read();
        boolean isNew = k.id() == null || k.id().isBlank();
        Kunde saved = new Kunde(isNew ? UUID.randomUUID().toString() : k.id(), k.mandantId(), k.kundennummer().trim(), k.name(),
            k.street(), k.zip(), k.city(), k.country(), k.vatId(), k.email(), k.buyerReference());
        if (numberTaken(all, saved)) {
            throw new IllegalArgumentException("Die Kundennummer " + saved.kundennummer() + " ist bereits vergeben.");
        }
        if (isNew) {
            all.add(saved);
        } else {
            int i = all.stream().map(Kunde::id).toList().indexOf(saved.id());
            if (i < 0) {
                throw new IllegalArgumentException("Kunde nicht gefunden.");
            }
            all.set(i, saved);
        }
        write(all);
        audit.append(isNew ? "kunde-angelegt" : "kunde-geaendert", Map.of("id", saved.id()));
        return saved;
    }

    public synchronized void remove(String id) throws IOException {
        List<Kunde> all = read();
        if (all.removeIf(k -> k.id().equals(id))) {
            write(all);
            audit.append("kunde-geloescht", Map.of("id", id));
        }
    }

    public static boolean numberTaken(List<Kunde> kunden, Kunde k) {
        return !k.kundennummer().isBlank() && kunden.stream().anyMatch(o -> !o.id().equals(k.id())
            && o.mandantId().equals(k.mandantId()) && o.kundennummer().equalsIgnoreCase(k.kundennummer().trim()));
    }

    private List<Kunde> read() throws IOException {
        return Files.exists(file)
            ? new ArrayList<>(Json.mapper().readValue(file.toFile(), new TypeReference<List<Kunde>>() { }))
            : new ArrayList<>();
    }

    private void write(List<Kunde> all) throws IOException {
        AtomicFiles.write(file, Json.mapper().writeValueAsBytes(all));
    }
}
