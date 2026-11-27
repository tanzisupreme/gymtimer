package redline.ui;

import redline.app.WorkoutState;
import redline.ui.dialogs.Dialogs;
import redline.ui.panels.EditorPanel;
import redline.ui.panels.PresetsPanel;
import redline.ui.panels.SessionPanel;
import redline.ui.panels.TimerPanel;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/** Finestra principale: assembla header, preset, editor/sessione e timer di recupero. */
public final class MainWindow extends JFrame {
    private final WorkoutState state = new WorkoutState();
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);

    private final TimerPanel timerPanel = new TimerPanel();
    private final PresetsPanel presetsPanel = new PresetsPanel(state, this::refreshAll);
    private final EditorPanel editorPanel = new EditorPanel(state, this::refreshAll, this::startWorkout);
    private final SessionPanel sessionPanel = new SessionPanel(timerPanel, () -> cards.show(center, "editor"));

    public MainWindow() {
        super("Redline \u2014 Workout Planner");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        center.setOpaque(false);
        center.add(editorPanel, "editor");
        center.add(sessionPanel, "session");

        JPanel timerWrap = new JPanel(new BorderLayout());
        timerWrap.setOpaque(false);
        timerWrap.setBorder(new EmptyBorder(16, 8, 16, 16));
        timerWrap.add(timerPanel);

        add(buildHeader(), BorderLayout.NORTH);
        add(presetsPanel, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        add(timerWrap, BorderLayout.EAST);

        setSize(1180, 760);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
    }

    private JComponent buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Color.BLACK);
        h.setBorder(new CompoundBorder(new MatteBorder(0, 0, 2, 0, Theme.RED), new EmptyBorder(14, 22, 14, 22)));
        JLabel logo = new JLabel("<html><span style='color:#F2F2F2'>RED</span><span style='color:#E10600'>LINE</span></html>");
        logo.setFont(Theme.font(Font.BOLD, 28f));
        JLabel sub = new JLabel("WORKOUT PLANNER");
        sub.setForeground(Theme.MUTED);
        sub.setFont(Theme.font(Font.BOLD, 12f));
        h.add(logo, BorderLayout.WEST);
        h.add(sub, BorderLayout.EAST);
        return h;
    }

    private void refreshAll() {
        presetsPanel.refresh();
        editorPanel.refresh();
    }

    private void startWorkout() {
        if (state.current().isEmpty()) {
            Dialogs.info(this, "Inizia allenamento", "Aggiungi almeno un esercizio per iniziare.");
            return;
        }
        sessionPanel.begin(state.currentPresetName(), state.copyOfCurrent());
        cards.show(center, "session");
    }
}
