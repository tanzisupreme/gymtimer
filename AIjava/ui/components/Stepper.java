package redline.ui.components;

import redline.ui.dialogs.Dialogs;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Selettore numerico  [-] valore [+]  */
public final class Stepper extends JPanel {
    private final JTextField field = Dialogs.field("");
    private final RedButton minus = new RedButton("-", false).compact();
    private final RedButton plus = new RedButton("+", false).compact();
    private final int min, max;
    private int value;
    private Runnable onChange;

    public Stepper(int value, int min, int max, int step) {
        super(new BorderLayout(6, 0));
        setOpaque(false);
        this.min = min;
        this.max = max;
        this.value = clamp(value);
        field.setText(String.valueOf(this.value));
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.setColumns(4);
        minus.addActionListener(e -> setValue(getValue() - step));
        plus.addActionListener(e -> setValue(getValue() + step));
        field.addActionListener(e -> setValue(getValue()));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { setValue(getValue()); }
        });
        add(minus, BorderLayout.WEST);
        add(field, BorderLayout.CENTER);
        add(plus, BorderLayout.EAST);
    }

    private int clamp(int v) {
        return Math.max(min, Math.min(max, v));
    }

    public void setOnChange(Runnable r) {
        this.onChange = r;
    }

    public int getValue() {
        try {
            return clamp(Integer.parseInt(field.getText().trim()));
        } catch (NumberFormatException e) {
            return value;
        }
    }

    public void setValue(int v) {
        v = clamp(v);
        boolean changed = v != value;
        value = v;
        field.setText(String.valueOf(v));
        if (changed && onChange != null) onChange.run();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        field.setEnabled(enabled);
        minus.setEnabled(enabled);
        plus.setEnabled(enabled);
    }
}
