package ui.components;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import manager.ThemeManager;
import manager.ThemeManager.Theme;

/** Pill-shaped custom-painted button with smooth hover animation. */
public class RoundedButton extends JButton {
    public enum Style { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Style style;
    private Icons.Type icon;
    private float hover = 0f, target = 0f;
    private boolean toggled;
    private int fontSize = 14, padX = 20, height = 40;
    private final javax.swing.Timer anim;

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setMargin(new Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Fx.font(fontSize, Font.BOLD));
        anim = new javax.swing.Timer(16, e -> {
            hover += (target - hover) * 0.35f;
            if (Math.abs(target - hover) < 0.02f) { hover = target; ((javax.swing.Timer) e.getSource()).stop(); }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { target = 1f; anim.start(); }
            @Override public void mouseExited(MouseEvent e) { target = 0f; anim.start(); }
        });
    }

    public RoundedButton icon(Icons.Type t) { icon = t; return this; }

    public RoundedButton size(int fontSize, int padX, int height) {
        this.fontSize = fontSize; this.padX = padX; this.height = height;
        setFont(Fx.font(fontSize, Font.BOLD));
        return this;
    }

    public void setToggled(boolean b) { toggled = b; repaint(); }
    public boolean isToggled() { return toggled; }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        String text = getText() == null ? "" : getText();
        int iconW = icon != null ? fontSize + 4 : 0;
        int w = text.isEmpty() ? height : Math.max(height, fm.stringWidth(text) + 2 * padX + (icon != null ? iconW + 8 : 0));
        return new Dimension(w, height);
    }

    @Override public Dimension getMinimumSize() { return getPreferredSize(); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        Theme t = ThemeManager.t();
        int w = getWidth(), h = getHeight();
        Style st = toggled ? Style.PRIMARY : style;
        Color bg, fg, border = null;
        switch (st) {
            case PRIMARY:
                bg = Fx.blend(t.accent, Fx.shade(t.accent, -0.18f), hover); fg = t.onAccent; break;
            case SECONDARY:
                bg = Fx.blend(t.soft, Fx.shade(t.soft, t.dark ? 0.08f : -0.06f), hover); fg = t.text; border = t.border; break;
            case GHOST:
                bg = Fx.alpha(t.soft, (int) (hover * 255)); fg = t.text; break;
            default:
                bg = Fx.blend(new Color(214, 84, 78), new Color(180, 60, 56), hover); fg = Color.WHITE; break;
        }
        if (getModel().isPressed()) bg = Fx.shade(bg, -0.1f);
        if (!isEnabled()) { bg = Fx.alpha(bg, 110); fg = Fx.alpha(fg, 130); if (border != null) border = Fx.alpha(border, 110); }
        g.setColor(bg);
        g.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        if (border != null) {
            g.setColor(border);
            g.draw(new RoundRectangle2D.Float(.5f, .5f, w - 1, h - 1, h, h));
        }
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        String text = getText() == null ? "" : getText();
        int iconS = fontSize + 4;
        int contentW = fm.stringWidth(text) + (icon != null ? iconS + (text.isEmpty() ? 0 : 8) : 0);
        int x = (w - contentW) / 2;
        g.setColor(fg);
        if (icon != null) {
            Icons.draw(g, icon, x, (h - iconS) / 2.0, iconS, fg);
            x += iconS + (text.isEmpty() ? 0 : 8);
        }
        g.drawString(text, x, (h - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
    }
}
