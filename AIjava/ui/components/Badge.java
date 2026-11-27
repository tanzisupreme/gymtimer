package redline.ui.components;

import redline.ui.Theme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Pallino rosso numerato. */
public final class Badge extends JComponent {
    private final String text;

    public Badge(int n) {
        text = String.valueOf(n);
        setPreferredSize(new Dimension(36, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.aa(g2);
        g2.setColor(Theme.RED);
        g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(Font.BOLD, 14f));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
