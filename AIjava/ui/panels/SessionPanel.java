package redline.ui.panels;

import redline.audio.Sound;
import redline.model.Exercise;
import redline.ui.Theme;
import redline.ui.components.CardPanel;
import redline.ui.components.RedButton;
import redline.ui.components.Ring;
import redline.util.Format;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * Sessione guidata: mostra serie e ripetizioni una alla volta.
 * Dopo ogni serie compare "E' ORA DI RECUPERARE" e parte il timer di recupero.
 * Negli esercizi a tempo l'anello del timer e' sempre visibile e, a fine tempo, suona.
 */
public final class SessionPanel extends JPanel {
    private final TimerPanel rest;

    private List<Exercise> list = new ArrayList<>();
    private String presetName;
    private int idx, setNum;
    private long startedAt;

    private final JLabel header = new JLabel("", SwingConstants.CENTER);
    private final JLabel name = new JLabel("", SwingConstants.CENTER);
    private final JLabel setLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel repsLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel nextLabel = new JLabel("", SwingConstants.CENTER);
    private final Ring workRing = new Ring(190);
    private final RedButton workBtn = new RedButton("AVVIA TIMER", false);
    private final RedButton doneBtn = new RedButton("SERIE COMPLETATA", true);
    private final RedButton skipBtn = new RedButton("Salta esercizio", false);
    private final RedButton readyBtn = new RedButton("PRONTO: INIZIA LA SERIE", true);
    private final RedButton exitBtn = new RedButton("Termina", false);

    private final javax.swing.Timer workTick = new javax.swing.Timer(100, e -> onWorkTick());
    private long workTotalMs, workRemainingMs, workEndNanos;
    private boolean workRunning;
    private boolean resting;

    public SessionPanel(TimerPanel rest, Runnable onExit) {
        super(new BorderLayout());
        this.rest = rest;
        setOpaque(false);
        setBorder(new EmptyBorder(16, 8, 16, 8));

        CardPanel card = new CardPanel(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        header.setFont(Theme.font(Font.BOLD, 13f));
        header.setForeground(Theme.MUTED);
        name.setFont(Theme.font(Font.BOLD, 32f));
        name.setForeground(Theme.TEXT);
        setLabel.setFont(Theme.font(Font.BOLD, 22f));
        setLabel.setForeground(Theme.RED);
        repsLabel.setFont(Theme.font(Font.BOLD, 44f));
        repsLabel.setForeground(Theme.TEXT);
        nextLabel.setFont(Theme.font(Font.PLAIN, 14f));
        nextLabel.setForeground(Theme.MUTED);

        JPanel line = new JPanel();
        line.setBackground(Theme.RED);
        Dimension ld = new Dimension(70, 3);
        line.setPreferredSize(ld);
        line.setMaximumSize(ld);
        line.setMinimumSize(ld);

        workRing.setMaximumSize(new Dimension(190, 190));
        doneBtn.setFont(Theme.font(Font.BOLD, 18f));
        doneBtn.setPreferredSize(new Dimension(320, 62));
        readyBtn.setFont(Theme.font(Font.BOLD, 18f));
        readyBtn.setPreferredSize(new Dimension(320, 62));
        readyBtn.setVisible(false);

        for (JComponent comp : new JComponent[]{header, name, setLabel, repsLabel, nextLabel, line, workRing, workBtn, doneBtn, readyBtn}) {
            comp.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottom.setOpaque(false);
        bottom.add(skipBtn);
        bottom.add(exitBtn);
        bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        bottom.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(header);
        card.add(Box.createVerticalStrut(6));
        card.add(name);
        card.add(Box.createVerticalStrut(10));
        card.add(line);
        card.add(Box.createVerticalStrut(14));
        card.add(setLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(repsLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(workRing);
        card.add(Box.createVerticalStrut(8));
        card.add(workBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(doneBtn);
        card.add(readyBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(nextLabel);
        card.add(Box.createVerticalGlue());
        card.add(bottom);
        add(card, BorderLayout.CENTER);

        workBtn.addActionListener(e -> toggleWork());
        doneBtn.addActionListener(e -> completeSet());
        readyBtn.addActionListener(e -> { rest.cancel(); loadExercise(); });
        rest.setOnFinish(this::restFinished);
        skipBtn.addActionListener(e -> skipExercise());
        exitBtn.addActionListener(e -> { stopWork(); onExit.run(); });
    }

    public void begin(String presetName, List<Exercise> exercises) {
        this.presetName = presetName;
        this.list = exercises;
        idx = 0;
        setNum = 1;
        startedAt = System.nanoTime();
        exitBtn.setText("Termina");
        skipBtn.setVisible(true);
        nextLabel.setVisible(true);
        loadExercise();
    }

    private void loadExercise() {
        stopWork();
        Exercise ex = list.get(idx);
        String base = presetName == null ? "ALLENAMENTO" : presetName.toUpperCase();
        header.setText(base + "  \u00B7  ESERCIZIO " + (idx + 1) + " DI " + list.size());
        name.setText(ex.name);
        setLabel.setText("SERIE " + setNum + " / " + ex.sets);
        resting = false;
        repsLabel.setFont(Theme.font(Font.BOLD, 44f));
        repsLabel.setForeground(Theme.TEXT);
        repsLabel.setText(ex.reps > 0
                ? ex.reps + (ex.reps == 1 ? " RIPETIZIONE" : " RIPETIZIONI")
                : (ex.workSec > 0 ? "A TEMPO" : " "));
        boolean timed = ex.workSec > 0;
        workRing.setVisible(timed);   // esercizi a tempo: il timer e' sempre visibile
        workBtn.setVisible(timed);
        doneBtn.setVisible(true);
        readyBtn.setVisible(false);
        workTotalMs = ex.workSec * 1000L;
        workRemainingMs = workTotalMs;
        workBtn.setText("AVVIA TIMER");
        paintWork();
        nextLabel.setText(idx + 1 < list.size()
                ? "Prossimo: " + list.get(idx + 1).name
                : "Ultimo esercizio \u2014 dai il massimo!");
        revalidate();
        repaint();
    }

    private void completeSet() {
        Exercise ex = list.get(idx);
        stopWork();
        if (setNum < ex.sets) {
            setNum++;
        } else {
            idx++;
            setNum = 1;
        }
        if (idx >= list.size()) {
            finish();
            return;
        }
        loadExercise();
        if (ex.restSec > 0) enterRest(ex.restSec);
    }

    /** Fine serie (o fine timer dell'esercizio): messaggio di recupero + parte il timer. */
    private void enterRest(int seconds) {
        resting = true;
        repsLabel.setFont(Theme.font(Font.BOLD, 34f));
        repsLabel.setForeground(Theme.RED_BRIGHT);
        repsLabel.setText("\u00C8 ORA DI RECUPERARE");
        doneBtn.setVisible(false);
        workBtn.setVisible(false);
        readyBtn.setVisible(true);
        rest.startWith(seconds);
        revalidate();
        repaint();
    }

    private void restFinished() {
        if (resting) repsLabel.setText("RECUPERO FINITO!");
    }

    private void skipExercise() {
        if (resting) rest.cancel();
        stopWork();
        idx++;
        setNum = 1;
        if (idx >= list.size()) finish();
        else loadExercise();
    }

    private void finish() {
        stopWork();
        long sec = (System.nanoTime() - startedAt) / 1_000_000_000L;
        header.setText(presetName == null ? "ALLENAMENTO" : presetName.toUpperCase());
        name.setText("ALLENAMENTO COMPLETATO");
        resting = false;
        readyBtn.setVisible(false);
        setLabel.setText("DURATA " + Format.mmss((int) sec));
        repsLabel.setFont(Theme.font(Font.BOLD, 44f));
        repsLabel.setForeground(Theme.TEXT);
        repsLabel.setText("OTTIMO LAVORO!");
        workRing.setVisible(false);
        workBtn.setVisible(false);
        doneBtn.setVisible(false);
        skipBtn.setVisible(false);
        nextLabel.setVisible(false);
        exitBtn.setText("Torna all'editor");
        revalidate();
        repaint();
    }

    // ---- timer dell'esercizio -------------------------------------------------
    private void toggleWork() {
        if (workRunning) {
            workRemainingMs = Math.max(0, (workEndNanos - System.nanoTime()) / 1_000_000L);
            stopWork();
            workBtn.setText("RIPRENDI");
            paintWork();
        } else {
            if (workRemainingMs <= 0) workRemainingMs = workTotalMs;
            workEndNanos = System.nanoTime() + workRemainingMs * 1_000_000L;
            workRunning = true;
            workTick.start();
            workBtn.setText("PAUSA");
        }
    }

    private void onWorkTick() {
        long rem = (workEndNanos - System.nanoTime()) / 1_000_000L;
        if (rem <= 0) {
            stopWork();
            workRemainingMs = 0;
            paintWork();
            Sound.timerEnd();   // notifica sonora: fine del timer dell'esercizio
            completeSet();
        } else {
            workRemainingMs = rem;
            paintWork();
        }
    }

    private void stopWork() {
        workTick.stop();
        workRunning = false;
    }

    private void paintWork() {
        long s = (workRemainingMs + 999) / 1000;
        double prog = workTotalMs == 0 ? 0 : workRemainingMs / (double) workTotalMs;
        workRing.set(prog, Format.mmss((int) s), "ESERCIZIO", false);
    }
}
