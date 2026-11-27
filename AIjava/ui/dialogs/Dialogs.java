package redline.ui.dialogs;

import redline.ui.Theme;
import redline.ui.components.RedButton;
import redline.util.Format;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;

/** Finestre di dialogo e componenti di testo/scorrimento in tema nero-rosso. */
public final class Dialogs {
    private Dialogs() {}

    public static JDialog base(Component parent, String title) {
        Window w = parent instanceof Window ? (Window) parent
                : (parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        JDialog d = new JDialog(w, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.getContentPane().setBackground(Theme.BG);
        d.setResizable(false);
        d.getRootPane().setBorder(new LineBorder(Theme.RED, 1));
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    public static void open(JDialog d, Component parent) {
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.TEXT);
        l.setFont(Theme.font(Font.PLAIN, 13f));
        return l;
    }

    private static Border fieldBorder(Color c) {
        return new CompoundBorder(new LineBorder(c, 1, true), new EmptyBorder(6, 8, 6, 8));
    }

    public static JTextField field(String text) {
        JTextField tf = new JTextField(text);
        tf.setBackground(Theme.CARD);
        tf.setForeground(Theme.TEXT);
        tf.setDisabledTextColor(Theme.MUTED);
        tf.setCaretColor(Theme.RED);
        tf.setSelectionColor(Theme.RED_DARK);
        tf.setSelectedTextColor(Theme.TEXT);
        tf.setFont(Theme.font(Font.PLAIN, 14f));
        final Border idle = fieldBorder(Theme.RED_DARK);
        final Border focus = fieldBorder(Theme.RED);
        tf.setBorder(idle);
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { tf.setBorder(focus); }
            @Override public void focusLost(FocusEvent e) { tf.setBorder(idle); }
        });
        return tf;
    }

    public static JPanel buttons(RedButton... bs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setBackground(Theme.BG);
        for (RedButton b : bs) p.add(b);
        return p;
    }

    /** Chiede un testo. Ritorna null se l'utente annulla. */
    public static String input(Component parent, String title, String prompt, String initial) {
        JDialog d = base(parent, title);
        String[] res = new String[1];
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(22, 26, 18, 26));
        p.add(label(prompt), BorderLayout.NORTH);
        JTextField tf = field(initial);
        tf.setColumns(24);
        p.add(tf, BorderLayout.CENTER);
        RedButton ok = new RedButton("Salva", true);
        RedButton cancel = new RedButton("Annulla", false);
        ok.addActionListener(e -> { res[0] = tf.getText().trim(); d.dispose(); });
        cancel.addActionListener(e -> d.dispose());
        JPanel south = buttons(cancel, ok);
        south.setBorder(new EmptyBorder(8, 0, 0, 0));
        p.add(south, BorderLayout.SOUTH);
        d.setContentPane(p);
        d.getRootPane().setDefaultButton(ok);
        open(d, parent);
        return res[0];
    }

    public static boolean confirm(Component parent, String title, String msg, String okText) {
        JDialog d = base(parent, title);
        boolean[] res = new boolean[1];
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(22, 26, 18, 26));
        p.add(label("<html><div style='width:280px'>" + Format.esc(msg) + "</div></html>"), BorderLayout.CENTER);
        RedButton ok = new RedButton(okText, true);
        RedButton cancel = new RedButton("Annulla", false);
        ok.addActionListener(e -> { res[0] = true; d.dispose(); });
        cancel.addActionListener(e -> d.dispose());
        p.add(buttons(cancel, ok), BorderLayout.SOUTH);
        d.setContentPane(p);
        d.getRootPane().setDefaultButton(ok);
        open(d, parent);
        return res[0];
    }

    public static void info(Component parent, String title, String msg) {
        JDialog d = base(parent, title);
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(22, 26, 18, 26));
        p.add(label("<html><div style='width:280px'>" + Format.esc(msg) + "</div></html>"), BorderLayout.CENTER);
        RedButton ok = new RedButton("OK", true);
        ok.addActionListener(e -> d.dispose());
        p.add(buttons(ok), BorderLayout.SOUTH);
        d.setContentPane(p);
        d.getRootPane().setDefaultButton(ok);
        open(d, parent);
    }

    /** Scrollbar sottile rossa su sfondo scuro. */
    public static void styleScroll(JScrollPane sp, Color bg) {
        sp.setBorder(null);
        sp.setBackground(bg);
        sp.getViewport().setBackground(bg);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        sp.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = Theme.RED_DARK;
                trackColor = bg;
            }
            @Override protected JButton createDecreaseButton(int o) { return zero(); }
            @Override protected JButton createIncreaseButton(int o) { return zero(); }
            private JButton zero() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.aa(g2);
                g2.setColor(isThumbRollover() ? Theme.RED : Theme.RED_DARK);
                g2.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 6, 6);
                g2.dispose();
            }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(bg);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
    }
}
