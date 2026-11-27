package redline;

import redline.ui.MainWindow;
import redline.ui.Theme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto di ingresso dell'applicazione. */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFonts", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // si usa il look and feel di default
            }
            UIManager.put("Button.disabledText", Theme.MUTED);
            new MainWindow().setVisible(true);
        });
    }
}
