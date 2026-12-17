package ui.components;

import java.awt.*;
import javax.swing.JLabel;
import manager.ThemeManager;
import manager.ThemeManager.Theme;

/** Label whose colour follows the active theme. */
public class ThemedLabel extends JLabel {
    public enum Kind { TEXT, MUTED, ACCENT, ON_ACCENT, DANGER }
    private Kind kind;
    private boolean strike;

    public ThemedLabel(String text, float size, boolean bold, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Fx.font(size, bold ? Font.BOLD : Font.PLAIN));
    }

    public ThemedLabel(String text, float size, boolean bold) { this(text, size, bold, Kind.TEXT); }

    public void setKind(Kind k) { kind = k; repaint(); }
    public void setStrike(boolean s) { strike = s; repaint(); }

    @Override public Color getForeground() {
        Theme t = ThemeManager.t();
        Kind k = kind == null ? Kind.TEXT : kind;
        switch (k) {
            case MUTED: return t.muted;
            case ACCENT: return t.accent;
            case ON_ACCENT: return t.onAccent;
            case DANGER: return new Color(214, 84, 78);
            default: return t.text;
        }
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (strike && getText() != null) {
            FontMetrics fm = getFontMetrics(getFont());
            int w = Math.min(fm.stringWidth(getText()), getWidth() - getInsets().left);
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() * 6 / 10;
            g.setColor(getForeground());
            g.drawLine(getInsets().left, y, getInsets().left + w, y);
        }
    }
}
