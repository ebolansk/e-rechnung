// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.ui;

import io.github.ebolansk.erechnung.kunde.Kunde;
import io.github.ebolansk.erechnung.kunde.KundenMatcher;
import io.github.ebolansk.erechnung.kunde.KundenStore;
import io.github.ebolansk.erechnung.model.Party;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Der Kundenstamm-Teil im Tab „Käufer“: Auswahl, Kundennummer, Füllen leerer Felder und Hinweise auf Abweichungen.
 * Was auf der Rechnung steht, wird nie von selbst überschrieben.
 */
final class KundenSection {
    private static final Color FILLED = new Color(217, 236, 255);
    private static final String[] LABELS = {"Name", "Straße", "PLZ", "Ort", "Land", "USt-IdNr.", "E-Mail", "Käuferreferenz"};

    final JComboBox<String> choice = new JComboBox<>(new String[] {"– keiner –"});
    final JTextField number = new JTextField();
    final JPanel hints = new JPanel();
    final JCheckBox save = new JCheckBox("Kunde speichern");
    private final JTextField[] fields;
    /** Aus dem Stamm eingesetzte Werte; solange sie unverändert sind, gelten sie als „aus Kundenstamm“. */
    private final Map<JTextField, String> filled = new LinkedHashMap<>();
    private List<Kunde> kunden = List.of();
    private String mandantId;
    private Kunde selected;
    private String warning = "";
    private String shown = "";
    private Runnable onChange = () -> { };
    private boolean loading;

    /** Reihenfolge wie {@link #values(Kunde)}. */
    KundenSection(JTextField... fields) {
        this.fields = fields;
        hints.setLayout(new BoxLayout(hints, BoxLayout.Y_AXIS));
        choice.setEnabled(false);
        choice.addActionListener(e -> {
            if (!loading) {
                select(choice.getSelectedIndex() <= 0 ? null : kunden.get(choice.getSelectedIndex() - 1));
                warning = "";
                onChange.run();
            }
        });
        save.addActionListener(e -> onChange.run());
    }

    void onChange(Runnable r) {
        onChange = r;
        Ui.onChange(number, r);
    }

    void load(String mandant, List<Kunde> list, String numberFromPdf) {
        loading = true;
        mandantId = mandant;
        kunden = list;
        list.forEach(k -> choice.addItem(k.name() + (k.kundennummer().isBlank() ? "" : " (" + k.kundennummer() + ")")));
        choice.setEnabled(!list.isEmpty());
        number.setText(numberFromPdf);
        loading = false;
        rematch();
    }

    /** Sucht den Kunden zu den aktuellen Feldern, solange noch keiner gewählt ist. */
    void rematch() {
        if (selected != null || mandantId == null) {
            return;
        }
        var match = KundenMatcher.match(kunden, number.getText(), new Party(text(0), text(1), text(2), text(3), text(4), text(5),
            "", text(6), "", ""));
        warning = match.warning();
        match.kunde().ifPresent(k -> {
            loading = true;
            choice.setSelectedIndex(kunden.indexOf(k) + 1);
            loading = false;
            select(k);
        });
    }

    private void select(Kunde k) {
        loading = true;
        filled.forEach((f, v) -> {
            if (f.getText().equals(v)) {
                f.setText("");
            }
            f.setBackground(javax.swing.UIManager.getColor("TextField.background"));
            f.setToolTipText(null);
        });
        filled.clear();
        selected = k;
        save.setSelected(false);
        if (k != null) {
            String[] stored = values(k);
            for (int i = 0; i < fields.length; i++) {
                if (text(i).isEmpty() && !stored[i].isBlank()) {
                    fill(fields[i], stored[i]);
                }
            }
            if (number.getText().isBlank() && !k.kundennummer().isBlank()) {
                fill(number, k.kundennummer());
            }
        }
        loading = false;
    }

    private void fill(JTextField f, String value) {
        f.setText(value);
        filled.put(f, value);
        f.setToolTipText("aus Kundenstamm");
    }

    /** Markierungen und Hinweise an den aktuellen Stand anpassen. */
    void update() {
        if (loading || mandantId == null) {
            return;
        }
        filled.forEach((f, v) -> {
            if (f.getText().equals(v)) {
                f.setBackground(FILLED);
            } else {
                f.setBackground(javax.swing.UIManager.getColor("TextField.background"));
                f.setToolTipText(null);
            }
        });
        List<Integer> differing = differing();
        save.setText(selected == null ? "Kunde speichern" : "Kundenstamm mit diesen Werten aktualisieren");
        save.setVisible(selected == null || changed());
        // Nur bei geändertem Inhalt neu aufbauen, sonst verliert das Häkchen beim Tippen den Fokus.
        String state = warning + "|" + (selected == null ? "" : selected.id()) + "|"
            + differing.stream().map(i -> i + "=" + text(i)).toList();
        if (state.equals(shown)) {
            return;
        }
        shown = state;
        hints.removeAll();
        if (!warning.isEmpty()) {
            hints.add(note(warning));
        }
        if (!differing.isEmpty()) {
            hints.add(note("Abweichende Kundendaten:"));
            for (int i : differing) {
                String stored = values(selected)[i];
                JPanel row = new JPanel(new java.awt.BorderLayout(8, 0));
                row.add(new JLabel("<html>" + LABELS[i] + "<br>Rechnung: " + esc(text(i)) + "<br>Stamm: " + esc(stored) + "</html>"),
                    java.awt.BorderLayout.CENTER);
                JButton use = new JButton("Stamm verwenden");
                use.addActionListener(e -> fields[i].setText(stored));
                row.add(use, java.awt.BorderLayout.EAST);
                row.setAlignmentX(0);
                hints.add(row);
            }
        }
        save.setAlignmentX(0);
        hints.add(save);
        hints.revalidate();
        hints.repaint();
    }

    private static JLabel note(String text) {
        JLabel l = new JLabel("<html><body style='width:360px'>" + esc(text) + "</body></html>");
        l.setForeground(new Color(176, 0, 32));
        l.setAlignmentX(0);
        return l;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;");
    }

    boolean needsAttention() {
        return !warning.isEmpty() || !differing().isEmpty();
    }

    /** Felder, die auf Rechnung und im Stamm beide gefüllt und verschieden sind. */
    List<Integer> differing() {
        List<Integer> d = new ArrayList<>();
        if (selected != null) {
            String[] stored = values(selected);
            for (int i = 0; i < fields.length; i++) {
                if (!text(i).isEmpty() && !stored[i].isBlank() && !norm(i, text(i)).equals(norm(i, stored[i]))) {
                    d.add(i);
                }
            }
        }
        return d;
    }

    private boolean changed() {
        return !merged().equals(selected);
    }

    List<String> problems() {
        return save.isSelected() && save.isVisible() && KundenStore.numberTaken(kunden, merged())
            ? List.of("Die Kundennummer " + number.getText().trim() + " ist bereits vergeben (Tab „Käufer“).")
            : List.of();
    }

    Optional<Kunde> toSave() {
        return mandantId != null && save.isSelected() && save.isVisible() ? Optional.of(merged()) : Optional.empty();
    }

    /** Der Stand der Maske; leere Felder löschen nichts, was im Stamm steht. */
    private Kunde merged() {
        String[] old = selected == null ? null : values(selected);
        String[] v = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            v[i] = text(i).isEmpty() && old != null ? old[i] : text(i);
        }
        String no = number.getText().trim();
        if (no.isEmpty() && selected != null) {
            no = selected.kundennummer();
        }
        return new Kunde(selected == null ? "" : selected.id(), mandantId, no, v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7]);
    }

    private static String[] values(Kunde k) {
        return new String[] {k.name(), k.street(), k.zip(), k.city(), k.country(), k.vatId(), k.email(), k.buyerReference()};
    }

    private String text(int i) {
        return fields[i].getText().trim();
    }

    private static String norm(int i, String s) {
        return (i == 5 ? s.replaceAll("\\s+", "") : s.trim()).toLowerCase(java.util.Locale.GERMAN);
    }
}
