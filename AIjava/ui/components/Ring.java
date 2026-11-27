package redline.ui.components;

import redline.ui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;

/** Anello di avanzamento con tempo al centro. */
public final class Ring extends JComponent {
    private double progress = 1;
    private String text = "00:00";
    private String caption = "";
    private boolean alert;

    public Ring(int size) {
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    public void set(double progress, String text, String caption, boolean alert) {
        this.progress = progress;
        this.text = text;
        this.caption = caption;
        this.alert = alert;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.aa(g2);
        int pad = 14;
        int size = Math.min(getWidth(), getHeight()) - pad * 2;
        int x = (getWidth() - size) / 2, y = (getHeight() - size) / 2;

        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.TRACK);
        g2.drawOval(x, y, size, size);

        double p = Math.max(0, Math.min(1, progress));
        if (alert) {
            g2.setColor(Theme.RED_BRIGHT);
            g2.drawOval(x, y, size, size);
        } else if (p > 0.002) {
            g2.setColor(Theme.RED);
            g2.draw(new Arc2D.Double(x, y, size, size, 90, -360 * p, Arc2D.OPEN));
        }

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(16, size / 4)));
        g2.setColor(alert ? Theme.RED_BRIGHT : Theme.TEXT);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(text)) / 2;
        int ty = getHeight() / 2 + (fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(text, tx, ty);

        g2.setFont(Theme.font(Font.BOLD, 11f));
        g2.setColor(Theme.MUTED);
        fm = g2.getFontMetrics();
        g2.drawString(caption, (getWidth() - fm.stringWidth(caption)) / 2, ty + 26);
        g2.dispose();
    }
}
