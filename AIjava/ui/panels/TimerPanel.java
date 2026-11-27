package redline.ui.panels;

import redline.audio.Sound;
import redline.ui.Theme;
import redline.ui.components.CardPanel;
import redline.ui.components.RedButton;
import redline.ui.components.Ring;
import redline.ui.components.Stepper;
import redline.util.Format;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/** Timer di recupero, sempre visibile a destra. Al termine suona e lampeggia. */
public final class TimerPanel extends CardPanel {
    private final Ring ring = new Ring(240);
    private final Stepper secs = new Stepper(90, 5, 3600, 5);
    private final RedButton startBtn = new RedButton("AVVIA", true);
    private final RedButton resetBtn = new RedButton("RESET", false);
    private final List<RedButton> quick = new ArrayList<>();
    private final javax.swing.Timer tick;
    private final javax.swing.Timer flash;

    private long totalMs = 90_000, remainingMs = 90_000, endNanos;
    private boolean running, alert;
    private int flashTicks;
    private Runnable onFinish;

    public TimerPanel() {
        super(new GridBagLayout());
        setPreferredSize(new Dimension(310, 100));

        JLabel title = new JLabel("TIMER DI RECUPERO");
        title.setForeground(Theme.RED);
        title.setFont(Theme.font(Font.BOLD, 13f));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel hint = new JLabel("Durata (secondi)");
        hint.setForeground(Theme.MUTED);
        hint.setFont(Theme.font(Font.PLAIN, 12f));
        hint.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel quickPanel = new JPanel(new GridLayout(2, 3, 6, 6));
        quickPanel.setOpaque(false);
        for (int q : new int[]{30, 45, 60, 90, 120, 180}) {
            RedButton b = new RedButton(Format.human(q), false).compact();
            b.addActionListener(e -> applySeconds(q));
            quick.add(b);
            quickPanel.add(b);
        }

        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);
        row.add(startBtn);
        row.add(resetBtn);

        JPanel stepperWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        stepperWrap.setOpaque(false);
        stepperWrap.add(secs);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.CENTER;

        c.gridy = 0; c.insets = new Insets(0, 0, 4, 0); add(title, c);
        c.gridy = 1; c.weighty = 1; c.fill = GridBagConstraints.BOTH; c.insets = new Insets(0, 0, 8, 0); add(ring, c);
        c.weighty = 0; c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 2; c.insets = new Insets(0, 0, 4, 0); add(hint, c);
        c.gridy = 3; c.insets = new Insets(0, 0, 10, 0); add(stepperWrap, c);
        c.gridy = 4; c.insets = new Insets(0, 0, 12, 0); add(quickPanel, c);
        c.gridy = 5; c.insets = new Insets(0, 0, 0, 0); add(row, c);

        tick = new javax.swing.Timer(50, e -> onTick());
        flash = new javax.swing.Timer(280, e -> {
            flashTicks++;
            alert = (flashTicks % 2 == 1);
            if (flashTicks >= 10) {
                alert = false;
                ((javax.swing.Timer) e.getSource()).stop();
            }
            update();
        });

        startBtn.addActionListener(e -> { if (running) pause(); else start(); });
        resetBtn.addActionListener(e -> reset());
        secs.setOnChange(() -> setSeconds(secs.getValue()));
        update();
    }

    /** Chiamato quando il conto alla rovescia arriva a zero. */
    public void setOnFinish(Runnable r) {
        this.onFinish = r;
    }

    /** Ferma il timer e lo riporta alla durata impostata. */
    public void cancel() {
        reset();
    }

    /** Usato dalla sessione guidata: imposta la durata e parte subito. */
    public void startWith(int seconds) {
        if (seconds <= 0) return;
        tick.stop();
        running = false;
        stopFlash();
        totalMs = seconds * 1000L;
        remainingMs = totalMs;
        secs.setValue(seconds);
        start();
    }

    private void applySeconds(int s) {
        secs.setValue(s);
        setSeconds(s);
    }

    private void setSeconds(int s) {
        if (running) return;
        stopFlash();
        totalMs = s * 1000L;
        remainingMs = totalMs;
        update();
    }

    private void start() {
        if (remainingMs <= 0) remainingMs = totalMs;
        stopFlash();
        endNanos = System.nanoTime() + remainingMs * 1_000_000L;
        running = true;
        tick.start();
        update();
    }

    private void pause() {
        remainingMs = Math.max(0, (endNanos - System.nanoTime()) / 1_000_000L);
        running = false;
        tick.stop();
        update();
    }

    private void reset() {
        tick.stop();
        running = false;
        stopFlash();
        remainingMs = totalMs;
        update();
    }

    private void onTick() {
        long rem = (endNanos - System.nanoTime()) / 1_000_000L;
        if (rem <= 0) {
            finish();
        } else {
            remainingMs = rem;
            update();
        }
    }

    private void finish() {
        tick.stop();
        running = false;
        remainingMs = 0;
        flashTicks = 0;
        flash.restart();
        update();
        Sound.timerEnd();
        if (onFinish != null) onFinish.run();
    }

    private void stopFlash() {
        flash.stop();
        alert = false;
    }

    private void update() {
        double prog = totalMs == 0 ? 0 : remainingMs / (double) totalMs;
        long s = (remainingMs + 999) / 1000;
        String caption = running ? "RECUPERO"
                : (remainingMs <= 0 ? "VIA! AL LAVORO" : (remainingMs < totalMs ? "IN PAUSA" : "PRONTO"));
        ring.set(prog, Format.mmss((int) s), caption, alert);
        startBtn.setText(running ? "PAUSA" : (remainingMs > 0 && remainingMs < totalMs ? "RIPRENDI" : "AVVIA"));
        boolean free = !running;
        secs.setEnabled(free);
        for (RedButton b : quick) b.setEnabled(free);
    }
}
