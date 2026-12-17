package ui.components;

import java.awt.*;
import javax.swing.JPanel;

/** Label + [-] value [+] control used for hour / minute selection. */
public class Stepper extends JPanel {
    private int value, min, max;
    private final ThemedLabel valueLabel;
    private final RoundedButton minus, plus;
    private Runnable onChange;

    public Stepper(String title, int value, int min, int max) {
        super(new BorderLayout(0, 6));
        setOpaque(false);
        this.value = value; this.min = min; this.max = max;
        ThemedLabel t = new ThemedLabel(title, 12, true, ThemedLabel.Kind.MUTED);
        t.setHorizontalAlignment(ThemedLabel.CENTER);
        valueLabel = new ThemedLabel(format(), 30, true);
        valueLabel.setHorizontalAlignment(ThemedLabel.CENTER);
        minus = new RoundedButton("-", RoundedButton.Style.SECONDARY).size(18, 14, 38);
        plus = new RoundedButton("+", RoundedButton.Style.SECONDARY).size(18, 14, 38);
        minus.addActionListener(e -> setValue(this.value - 1, true));
        plus.addActionListener(e -> setValue(this.value + 1, true));
        JPanel row = Fx.panel(new BorderLayout(8, 0));
        row.add(minus, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.CENTER);
        row.add(plus, BorderLayout.EAST);
        add(t, BorderLayout.NORTH);
        add(row, BorderLayout.CENTER);
    }

    private String format() { return String.format("%02d", value); }
    public int getValue() { return value; }
    public void setOnChange(Runnable r) { onChange = r; }

    public void setValue(int v, boolean notify) {
        value = Math.max(min, Math.min(max, v));
        valueLabel.setText(format());
        if (notify && onChange != null) onChange.run();
    }

    public void setMax(int newMax) { max = newMax; }

    @Override public void setEnabled(boolean b) {
        super.setEnabled(b);
        minus.setEnabled(b);
        plus.setEnabled(b);
    }
}
