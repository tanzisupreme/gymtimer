package redline.ui.components;

import redline.ui.Theme;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

/** Pannello "card" con angoli arrotondati e bordo rosso scuro. */
public class CardPanel extends JPanel {

    public CardPanel(LayoutManager lm) {
        super(lm);
        setOpaque(false);
        setBackground(Theme.CARD);
        setBorder(new EmptyBorder(14, 16, 14, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.aa(g2);
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
        g2.setColor(Theme.RED_DARK);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 18, 18));
        g2.dispose();
        super.paintComponent(g);
    }
}
