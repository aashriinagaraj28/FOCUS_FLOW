package ui.components;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import manager.ThemeManager;
import manager.ThemeManager.Theme;

/** Multi-line text input (or plain wrapped text when {@code plain} is true). */
public class ThemedTextArea extends JTextArea {
    private final boolean plain;

    public ThemedTextArea(int rows, int cols, boolean plain) {
        super(rows, cols);
        this.plain = plain;
        setOpaque(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setFont(Fx.font(14, Font.PLAIN));
        if (plain) {
            setEditable(false);
            setFocusable(false);
            setBorder(new EmptyBorder(0, 0, 0, 0));
        } else {
            setBorder(new EmptyBorder(10, 14, 10, 14));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }
    }

    @Override public Color getForeground() { return ThemeManager.t().text; }
    @Override public Color getCaretColor() { return ThemeManager.t().accent; }
    @Override public Color getSelectionColor() { return Fx.alpha(ThemeManager.t().accent, 90); }
    @Override public Color getSelectedTextColor() { return ThemeManager.t().text; }

    @Override protected void paintComponent(Graphics g0) {
        if (!plain) {
            Graphics2D g = (Graphics2D) g0.create();
            Fx.aa(g);
            Theme t = ThemeManager.t();
            g.setColor(t.input);
            g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
            g.setColor(hasFocus() ? t.accent : t.border);
            g.setStroke(new BasicStroke(hasFocus() ? 2f : 1f));
            g.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 24, 24));
            g.dispose();
        }
        super.paintComponent(g0);
    }
}
