package redline.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Colori e font dell'app: base nera, dettagli rossi. */
public final class Theme {
    public static final Color BG = new Color(0x0A0A0A);
    public static final Color PANEL = new Color(0x131313);
    public static final Color CARD = new Color(0x1B1B1B);
    public static final Color RED = new Color(0xE10600);
    public static final Color RED_BRIGHT = new Color(0xFF2A24);
    public static final Color RED_DARK = new Color(0x7A0300);
    public static final Color TEXT = new Color(0xF2F2F2);
    public static final Color MUTED = new Color(0x8C8C8C);
    public static final Color TRACK = new Color(0x2B2B2B);

    private Theme() {}

    public static Font font(int style, float size) {
        return new Font(Font.SANS_SERIF, Font.PLAIN, 12).deriveFont(style, size);
    }

    /** Attiva l'antialiasing su forme e testo. */
    public static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
