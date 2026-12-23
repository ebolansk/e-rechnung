// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 E-Rechnung-Tool contributors
package io.github.ebolansk.erechnung.ui;

import io.github.ebolansk.erechnung.kunde.Kunde;
import io.github.ebolansk.erechnung.kunde.KundenStore;
import io.github.ebolansk.erechnung.mandant.Mandant;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.IOException;
import java.util.Optional;
import javax.swing.DefaultListModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Kunden eines Mandanten ansehen, anlegen, ändern und löschen. */
final class KundenDialog extends JDialog {
    private final KundenStore store;
    private final String mandantId;
    private final DefaultListModel<Kunde> model = new DefaultListModel<>();

    KundenDialog(Window owner, KundenStore store, Mandant mandant) {
        super(owner, "Kunden von " + mandant.name(), ModalityType.APPLICATION_MODAL);
        this.store = store;
        this.mandantId = mandant.id();
        JList<Kunde> list = new JList<>(model);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object value, int i, boolean sel, boolean focus) {
                Kunde k = (Kunde) value;
                return super.getListCellRendererComponent(l, k.name() + (k.kundennummer().isBlank() ? "" : "  (" + k.kundennummer() + ")")
                    + (k.email().isBlank() ? "" : "  " + k.email()), i, sel, focus);
            }
        });
        JButton add = new JButton("Anlegen…");
        JButton edit = new JButton("Bearbeiten…");
        JButton remove = new JButton("Löschen…");
        JButton close = new JButton("Schließen");
        add.addActionListener(e -> edit(new Kunde("", mandantId, "", "", "", "", "", "DE", "", "", "")));
        edit.addActionListener(e -> Optional.ofNullable(list.getSelectedValue()).ifPresent(this::edit));
        remove.addActionListener(e -> {
            Kunde k = list.getSelectedValue();
            if (k != null && JOptionPane.showConfirmDialog(this, "Kunde „" + k.name() + "“ löschen?", "Kunde löschen",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    store.remove(k.id());
                } catch (IOException ex) {
                    error(ex);
                }
                reload();
            }
        });
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add);
        buttons.add(edit);
        buttons.add(remove);
        buttons.add(close);
        setLayout(new BorderLayout());
        add(new JScrollPane(list), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(620, 420));
        pack();
        setLocationRelativeTo(owner);
        reload();
    }

    /** Bleibt bei einem Fehler mit den Eingaben offen. */
    private void edit(Kunde k) {
        String[] values = {k.kundennummer(), k.name(), k.street(), k.zip(), k.city(), k.country(), k.vatId(), k.email(),
            k.buyerReference()};
        String[] labels = {"Kundennummer", "Name *", "Straße", "PLZ", "Ort", "Land (ISO)", "USt-IdNr.", "E-Mail",
            "Käuferreferenz / Leitweg-ID"};
        JTextField[] f = new JTextField[values.length];
        var form = new Ui.Form();
        for (int i = 0; i < f.length; i++) {
            f[i] = new JTextField(values[i], 28);
            form.row(labels[i], f[i]);
        }
        JPanel panel = form.build();
        while (JOptionPane.showConfirmDialog(this, panel, "Kunde", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
            == JOptionPane.OK_OPTION) {
            if (f[1].getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Bitte einen Namen angeben.", "Kunde", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            try {
                store.save(new Kunde(k.id(), mandantId, t(f[0]), t(f[1]), t(f[2]), t(f[3]), t(f[4]), t(f[5]).toUpperCase(),
                    t(f[6]).replaceAll("\\s+", ""), t(f[7]), t(f[8])));
                reload();
                return;
            } catch (IOException | IllegalArgumentException ex) {
                error(ex);
            }
        }
    }

    private static String t(JTextField f) {
        return f.getText().trim();
    }

    private void reload() {
        model.clear();
        try {
            store.ofMandant(mandantId).forEach(model::addElement);
        } catch (IOException e) {
            error(e);
        }
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Fehler", JOptionPane.ERROR_MESSAGE);
    }
}
