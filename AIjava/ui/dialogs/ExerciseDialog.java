package redline.ui.dialogs;

import redline.model.Exercise;
import redline.ui.Theme;
import redline.ui.components.RedButton;
import redline.ui.components.Stepper;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Finestra per creare o modificare un esercizio. */
public final class ExerciseDialog {
    private ExerciseDialog() {}

    /** Ritorna l'esercizio inserito, oppure null se l'utente annulla. */
    public static Exercise show(Component parent, Exercise existing) {
        Exercise base = existing != null ? existing : new Exercise("", 3, 10, 0, 60);
        JDialog d = Dialogs.base(parent, existing == null ? "Nuovo esercizio" : "Modifica esercizio");
        Exercise[] result = new Exercise[1];

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(22, 26, 18, 26));

        JTextField name = Dialogs.field(base.name);
        name.setColumns(20);
        Stepper sets = new Stepper(base.sets, 1, 50, 1);
        Stepper reps = new Stepper(base.reps, 0, 999, 1);
        Stepper work = new Stepper(base.workSec, 0, 3600, 5);
        Stepper rest = new Stepper(base.restSec, 0, 3600, 5);
        JLabel err = Dialogs.label(" ");
        err.setForeground(Theme.RED_BRIGHT);

        addRow(p, 0, "Nome esercizio", name, true);
        addRow(p, 1, "Serie", sets, false);
        addRow(p, 2, "Ripetizioni  (0 = esercizio a tempo)", reps, false);
        addRow(p, 3, "Timer esercizio in secondi  (0 = nessun timer)", work, false);
        addRow(p, 4, "Recupero in secondi  (0 = nessun recupero)", rest, false);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 10;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(10, 0, 0, 0);
        p.add(err, c);

        RedButton save = new RedButton("Salva", true);
        RedButton cancel = new RedButton("Annulla", false);
        save.addActionListener(e -> {
            String n = name.getText().trim();
            if (n.isEmpty()) {
                err.setText("Inserisci il nome dell'esercizio.");
                name.requestFocusInWindow();
                return;
            }
            result[0] = new Exercise(n, sets.getValue(), reps.getValue(), work.getValue(), rest.getValue());
            d.dispose();
        });
        cancel.addActionListener(e -> d.dispose());
        c.gridy = 11;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(12, 0, 0, 0);
        p.add(Dialogs.buttons(cancel, save), c);

        d.setContentPane(p);
        d.getRootPane().setDefaultButton(save);
        Dialogs.open(d, parent);
        return result[0];
    }

    private static void addRow(JPanel p, int row, String label, JComponent comp, boolean stretch) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row * 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(row == 0 ? 0 : 12, 0, 4, 0);
        JLabel l = Dialogs.label(label);
        l.setForeground(Theme.MUTED);
        p.add(l, c);
        c.gridy = row * 2 + 1;
        c.insets = new Insets(0, 0, 0, 0);
        c.fill = stretch ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        p.add(comp, c);
    }
}
