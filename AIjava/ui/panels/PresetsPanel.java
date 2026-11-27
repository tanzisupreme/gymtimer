package redline.ui.panels;

import redline.app.WorkoutState;
import redline.model.Preset;
import redline.ui.Theme;
import redline.ui.components.CardPanel;
import redline.ui.components.RedButton;
import redline.ui.dialogs.Dialogs;
import redline.util.Format;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Colonna di sinistra: elenco dei preset salvati (carica / elimina). */
public final class PresetsPanel extends JPanel {
    private final WorkoutState state;
    private final Runnable onChange;
    private final DefaultListModel<Preset> model = new DefaultListModel<>();
    private final JList<Preset> list = new JList<Preset>(model) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getModel().getSize() == 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.aa(g2);
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 12f));
                g2.drawString("Nessun preset salvato", 8, 20);
                g2.dispose();
            }
        }
    };

    /** @param onChange chiamato dopo aver caricato o eliminato un preset (aggiorna tutta la UI) */
    public PresetsPanel(WorkoutState state, Runnable onChange) {
        super(new BorderLayout());
        this.state = state;
        this.onChange = onChange;
        setOpaque(false);
        setBorder(new EmptyBorder(16, 16, 16, 8));

        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.setBackground(Theme.PANEL);
        card.setPreferredSize(new Dimension(240, 100));

        JLabel title = new JLabel("I MIEI PRESET");
        title.setForeground(Theme.RED);
        title.setFont(Theme.font(Font.BOLD, 13f));

        list.setOpaque(true);
        list.setBackground(Theme.PANEL);
        list.setCellRenderer(new Renderer());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) loadSelected();
            }
        });
        JScrollPane sp = new JScrollPane(list, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Dialogs.styleScroll(sp, Theme.PANEL);

        RedButton load = new RedButton("Carica", true);
        RedButton del = new RedButton("Elimina", false);
        load.addActionListener(e -> loadSelected());
        del.addActionListener(e -> deleteSelected());
        JPanel btns = new JPanel(new GridLayout(1, 2, 8, 0));
        btns.setOpaque(false);
        btns.add(load);
        btns.add(del);

        card.add(title, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        card.add(btns, BorderLayout.SOUTH);
        add(card);

        refresh();
    }

    /** Ricostruisce l'elenco e seleziona il preset corrente. */
    public void refresh() {
        model.clear();
        for (Preset p : state.presets()) model.addElement(p);
        String cur = state.currentPresetName();
        if (cur != null) {
            for (int i = 0; i < model.size(); i++) {
                if (model.get(i).name.equalsIgnoreCase(cur)) {
                    list.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void loadSelected() {
        Preset p = list.getSelectedValue();
        if (p == null) {
            Dialogs.info(this, "Carica preset", "Seleziona prima un preset dalla lista.");
            return;
        }
        if (state.hasUnsavedChanges()
                && !Dialogs.confirm(this, "Carica preset",
                "Le modifiche all'allenamento corrente non sono salvate e andranno perse. Continuare?", "Sostituisci")) {
            return;
        }
        state.loadPreset(p);
        onChange.run();
    }

    private void deleteSelected() {
        Preset p = list.getSelectedValue();
        if (p == null) {
            Dialogs.info(this, "Elimina preset", "Seleziona prima un preset dalla lista.");
            return;
        }
        if (!Dialogs.confirm(this, "Elimina preset", "Eliminare il preset \"" + p.name + "\"?", "Elimina")) return;
        if (!state.deletePreset(p)) {
            Dialogs.info(this, "Errore", "Non sono riuscito a salvare i preset su disco.");
        }
        onChange.run();
    }

    private static final class Renderer extends JLabel implements ListCellRenderer<Preset> {
        Renderer() {
            setOpaque(true);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Preset> l, Preset p, int index,
                                                      boolean sel, boolean focus) {
            int n = p.exercises.size();
            setText("<html><b>" + Format.esc(p.name) + "</b><br><span style='color:#8C8C8C;font-size:10px'>"
                    + n + (n == 1 ? " esercizio" : " esercizi") + "</span></html>");
            setFont(Theme.font(Font.PLAIN, 13f));
            setForeground(Theme.TEXT);
            setBackground(sel ? new Color(0x2A0705) : Theme.PANEL);
            setBorder(new CompoundBorder(new MatteBorder(0, 3, 0, 0, sel ? Theme.RED : Theme.PANEL),
                    new EmptyBorder(8, 10, 8, 10)));
            return this;
        }
    }
}
