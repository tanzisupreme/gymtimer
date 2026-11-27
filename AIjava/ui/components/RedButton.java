package redline.ui.components;

import redline.ui.Theme;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.Color;

/** Bottone arrotondato: pieno rosso oppure con contorno rosso. */
public class RedButton extends JButton {
    private final boolean filled;
    private boolean hover;
    private boolean compact;

    public RedButton(String text, boolean filled) {
        super(text);
        this.filled = filled;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Theme.TEXT);
        setFont(Theme.font(Font.BOLD, 13f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    /** Versione piccola del bottone (per frecce, +/-, azioni sulle righe). */
    public RedButton compact() {
        compact = true;
        setFont(Theme.font(Font.BOLD, 12f));
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) return super.getPreferredSize();
        Dimension d = super.getPreferredSize();
        if (compact) return new Dimension(Math.max(34, d.width + 6), 30);
        return new Dimension(d.width + 14, Math.max(d.height + 8, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.aa(g2);
        RoundRectangle2D shape = new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);
        if (!isEnabled()) {
            g2.setColor(Theme.CARD);
            g2.fill(shape);
            g2.setColor(Theme.TRACK);
            g2.setStroke(new BasicStroke(1.4f));
            g2.draw(shape);
        } else if (filled) {
            g2.setColor(hover ? Theme.RED_BRIGHT : Theme.RED);
            g2.fill(shape);
        } else {
            g2.setColor(hover ? new Color(0x2A0705) : Theme.CARD);
            g2.fill(shape);
            g2.setColor(hover ? Theme.RED_BRIGHT : Theme.RED);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
