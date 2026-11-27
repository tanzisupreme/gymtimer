package redline.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.awt.Toolkit;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Notifiche sonore. I suoni vengono generati al volo (onde sinusoidali), quindi
 * non servono file audio. Se la scheda audio non e' disponibile si usa il beep di sistema.
 */
public final class Sound {
    private static final float SAMPLE_RATE = 44100f;

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "redline-sound");
        t.setDaemon(true);
        return t;
    });

    /** {frequenza in Hz (0 = pausa), durata in ms}: tre beep brevi e uno lungo piu' acuto. */
    private static final double[][] TIMER_END = {
            {880, 170}, {0, 90}, {880, 170}, {0, 90}, {880, 170}, {0, 160}, {1320, 600}
    };

    private Sound() {}

    /** Suona al termine di qualsiasi timer (esercizio o recupero). */
    public static void timerEnd() {
        play(TIMER_END);
    }

    private static void play(double[][] notes) {
        EXEC.submit(() -> {
            try {
                byte[] pcm = synth(notes);
                AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
                    line.open(fmt);
                    line.start();
                    line.write(pcm, 0, pcm.length);
                    line.drain();
                }
            } catch (Exception e) {
                Toolkit.getDefaultToolkit().beep();
            }
        });
    }

    /** Genera audio PCM 16 bit mono little-endian. */
    static byte[] synth(double[][] notes) {
        int total = 0;
        for (double[] n : notes) total += (int) (SAMPLE_RATE * n[1] / 1000);
        byte[] out = new byte[total * 2];
        int pos = 0;
        int fade = (int) (SAMPLE_RATE * 0.010);
        for (double[] n : notes) {
            int len = (int) (SAMPLE_RATE * n[1] / 1000);
            for (int i = 0; i < len; i++) {
                double s = 0;
                if (n[0] > 0) {
                    double ph = 2 * Math.PI * n[0] * i / SAMPLE_RATE;
                    double env = Math.min(1.0, Math.min(i, len - 1 - i) / (double) fade);
                    s = (Math.sin(ph) * 0.75 + Math.sin(2 * ph) * 0.2) * env * 0.55;
                }
                short v = (short) (s * Short.MAX_VALUE);
                out[pos++] = (byte) (v & 0xFF);
                out[pos++] = (byte) ((v >> 8) & 0xFF);
            }
        }
        return out;
    }
}
