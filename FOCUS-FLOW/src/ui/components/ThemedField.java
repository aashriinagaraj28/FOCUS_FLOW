package ui.components;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import manager.ThemeManager;
import manager.ThemeManager.Theme;

/** Rounded single-line input that follows the active theme. */
public class ThemedField extends JTextField {
    private final String hint;

    public ThemedField(int columns, String hint) {
        super(columns);
        this.hint = hint;
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setFont(Fx.font(14, Font.PLAIN));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    @Override public Color getForeground() { return ThemeManager.t().text; }
    @Override public Color getCaretColor() { return ThemeManager.t().accent; }
    @Override public Color getSelectionColor() { return Fx.alpha(ThemeManager.t().accent, 90); }
    @Override public Color getSelectedTextColor() { return ThemeManager.t().text; }
    @Override public Color getDisabledTextColor() { return ThemeManager.t().muted; }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        Theme t = ThemeManager.t();
        int w = getWidth(), h = getHeight();
        g.setColor(t.input);
        g.fill(new RoundRectangle2D.Float(0, 0, w, h, 24, 24));
        g.setColor(hasFocus() ? t.accent : t.border);
        g.setStroke(new BasicStroke(hasFocus() ? 2f : 1f));
        g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 24, 24));
        g.dispose();
        super.paintComponent(g0);
        if (hint != null && getText().isEmpty() && !hasFocus()) {
            Graphics2D h2 = (Graphics2D) g0.create();
            Fx.aa(h2);
            h2.setFont(getFont());
            h2.setColor(Fx.alpha(t.muted, 170));
            FontMetrics fm = h2.getFontMetrics();
            h2.drawString(hint, getInsets().left, (h - fm.getHeight()) / 2 + fm.getAscent());
            h2.dispose();
        }
    }
}
