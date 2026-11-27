package redline.ui.panels;

import redline.app.WorkoutState;
import redline.model.Exercise;
import redline.ui.Theme;
import redline.ui.components.Badge;
import redline.ui.components.CardPanel;
import redline.ui.components.RedButton;
import redline.ui.dialogs.Dialogs;
import redline.ui.dialogs.ExerciseDialog;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.Collections;
import java.util.List;

/** Editor dell'allenamento corrente: elenco esercizi, salva preset, avvio. */
public final class EditorPanel extends JPanel {
    private final WorkoutState state;
    private final Runnable onChange;
    private final JPanel rowsPanel = new JPanel();
    private final JLabel titleLabel = new JLabel();
    private final JLabel summaryLabel = new JLabel();

    /**
     * @param onChange chiamato quando cambia qualcosa che riguarda anche l'elenco preset (salva / svuota)
     * @param onStart  chiamato quando si preme "Inizia allenamento"
     */
    public EditorPanel(WorkoutState state, Runnable onChange, Runnable onStart) {
        super(new BorderLayout(0, 12));
        this.state = state;
        this.onChange = onChange;
        setOpaque(false);
        setBorder(new EmptyBorder(16, 8, 16, 8));

        titleLabel.setFont(Theme.font(Font.BOLD, 26f));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryLabel.setFont(Theme.font(Font.PLAIN, 12f));
        summaryLabel.setForeground(Theme.MUTED);
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(titleLabel);
        head.add(Box.createVerticalStrut(2));
        head.add(summaryLabel);

        rowsPanel.setLayout(new BoxLayout(rowsPanel, BoxLayout.Y_AXIS));
        rowsPanel.setBackground(Theme.BG);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(Theme.BG);
        holder.add(rowsPanel, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(holder, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Dialogs.styleScroll(sp, Theme.BG);

        RedButton add = new RedButton("+ Aggiungi esercizio", true);
        RedButton save = new RedButton("Salva come preset", false);
        RedButton clear = new RedButton("Svuota", false);
        RedButton start = new RedButton("INIZIA ALLENAMENTO", true);
        start.setFont(Theme.font(Font.BOLD, 15f));
        start.setPreferredSize(new Dimension(100, 52));
        add.addActionListener(e -> addExercise());
        save.addActionListener(e -> savePreset());
        clear.addActionListener(e -> clearAll());
        start.addActionListener(e -> onStart.run());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(add);
        left.add(save);
        left.add(clear);
        JPanel bar = new JPanel(new BorderLayout(0, 10));
        bar.setOpaque(false);
        bar.add(left, BorderLayout.NORTH);
        bar.add(start, BorderLayout.SOUTH);

        add(head, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(bar, BorderLayout.SOUTH);

        refresh();
    }

    /** Ricostruisce titolo, riepilogo e righe degli esercizi. */
    public void refresh() {
        List<Exercise> current = state.current();
        rowsPanel.removeAll();
        if (current.isEmpty()) {
            CardPanel empty = new CardPanel(new BorderLayout());
            empty.setBorder(new EmptyBorder(36, 20, 36, 20));
            JLabel l = new JLabel("<html><div style='text-align:center'>Nessun esercizio.<br>"
                    + "Aggiungine uno oppure carica un preset.</div></html>", SwingConstants.CENTER);
            l.setForeground(Theme.MUTED);
            l.setFont(Theme.font(Font.PLAIN, 14f));
            empty.add(l);
            rowsPanel.add(empty);
        }
        for (int i = 0; i < current.size(); i++) {
            JComponent row = buildRow(i, current.get(i));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            rowsPanel.add(row);
            rowsPanel.add(Box.createVerticalStrut(8));
        }
        String presetName = state.currentPresetName();
        titleLabel.setText(presetName == null ? "Nuovo allenamento" : presetName);
        summaryLabel.setText(current.isEmpty() ? " "
                : current.size() + (current.size() == 1 ? " esercizio" : " esercizi") + "  \u00B7  "
                + state.totalSets() + " serie totali"
                + (state.hasUnsavedChanges()
                    ? (presetName == null ? "  \u00B7  non salvato come preset" : "  \u00B7  modifiche non salvate")
                    : "  \u00B7  preset caricato"));
        rowsPanel.revalidate();
        rowsPanel.repaint();
    }

    private JComponent buildRow(int i, Exercise ex) {
        List<Exercise> current = state.current();
        CardPanel row = new CardPanel(new BorderLayout(14, 0));
        row.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(new Badge(i + 1));

        JLabel nm = new JLabel(ex.name);
        nm.setFont(Theme.font(Font.BOLD, 16f));
        nm.setForeground(Theme.TEXT);
        JLabel dt = new JLabel(ex.details());
        dt.setFont(Theme.font(Font.PLAIN, 12f));
        dt.setForeground(Theme.MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(nm);
        text.add(Box.createVerticalStrut(3));
        text.add(dt);

        RedButton up = new RedButton("\u2191", false).compact();
        RedButton down = new RedButton("\u2193", false).compact();
        RedButton edit = new RedButton("Modifica", false).compact();
        RedButton del = new RedButton("\u00D7", false).compact();
        up.setEnabled(i > 0);
        down.setEnabled(i < current.size() - 1);
        up.addActionListener(e -> { Collections.swap(current, i, i - 1); refresh(); });
        down.addActionListener(e -> { Collections.swap(current, i, i + 1); refresh(); });
        edit.addActionListener(e -> {
            Exercise r = ExerciseDialog.show(this, current.get(i));
            if (r != null) { current.set(i, r); refresh(); }
        });
        del.addActionListener(e -> { current.remove(i); refresh(); });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        actions.add(up);
        actions.add(down);
        actions.add(edit);
        actions.add(del);
        JPanel actionsWrap = new JPanel(new GridBagLayout());
        actionsWrap.setOpaque(false);
        actionsWrap.add(actions);

        row.add(badgeWrap, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.add(actionsWrap, BorderLayout.EAST);
        return row;
    }

    private void addExercise() {
        Exercise e = ExerciseDialog.show(this, null);
        if (e != null) {
            state.current().add(e);
            refresh();
        }
    }

    private void clearAll() {
        if (!state.current().isEmpty()
                && !Dialogs.confirm(this, "Svuota allenamento",
                "Vuoi rimuovere tutti gli esercizi dall'allenamento corrente? I preset salvati non vengono toccati.",
                "Svuota")) {
            return;
        }
        state.clearCurrent();
        onChange.run();
    }

    private void savePreset() {
        if (state.current().isEmpty()) {
            Dialogs.info(this, "Salva preset", "Aggiungi almeno un esercizio prima di salvare il preset.");
            return;
        }
        String presetName = state.currentPresetName();
        String name = Dialogs.input(this, "Salva come preset", "Nome del preset", presetName == null ? "" : presetName);
        if (name == null || name.isBlank()) return;

        int existing = state.findPreset(name);
        if (existing >= 0 && !state.isCurrentPreset(name)
                && !Dialogs.confirm(this, "Preset esistente",
                "Esiste gi\u00E0 un preset chiamato \"" + state.presets().get(existing).name + "\". Vuoi sovrascriverlo?",
                "Sovrascrivi")) {
            return;
        }
        if (!state.saveCurrentAs(name)) {
            Dialogs.info(this, "Errore", "Non sono riuscito a salvare i preset su disco.");
        }
        onChange.run();
    }
}
