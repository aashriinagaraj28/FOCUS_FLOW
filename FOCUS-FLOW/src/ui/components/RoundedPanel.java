package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import manager.ThemeManager;
import manager.ThemeManager.Role;
import manager.ThemeManager.Theme;

/** Rounded, optionally shadowed panel whose colour is read live from the active theme. */
public class RoundedPanel extends JPanel {
    public static final int SHADOW = 8;
    private final Role role;
    private final int radius;
    private final boolean shadow;
    private boolean outline;

    public RoundedPanel(Role role, int radius, boolean shadow) {
        super(new BorderLayout());
        this.role = role;
        this.radius = radius;
        this.shadow = shadow;
        setOpaque(radius == 0 && !shadow);
    }

    public RoundedPanel(Role role, int radius, boolean shadow, LayoutManager lm) {
        this(role, radius, shadow);
        setLayout(lm);
    }

    public RoundedPanel outlined() { outline = true; return this; }

    /** Inner padding (the shadow margin is added automatically). */
    public RoundedPanel pad(int p) {
        int s = shadow ? SHADOW : 0;
        setBorder(BorderFactory.createEmptyBorder(s + p, s + p, s + p + (shadow ? 2 : 0), s + p));
        return this;
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        Theme t = ThemeManager.t();
        if (radius == 0) {
            g.setColor(t.role(role));
            g.fillRect(0, 0, getWidth(), getHeight());
        } else {
            int s = shadow ? SHADOW : 0;
            int w = getWidth() - 2 * s, h = getHeight() - 2 * s - (shadow ? 2 : 0);
            if (shadow) Fx.shadow(g, s, s, w, h, radius, s);
            g.setColor(t.role(role));
            g.fill(new RoundRectangle2D.Float(s, s, w, h, radius * 2f, radius * 2f));
            if (outline || (shadow && t.dark)) {
                g.setColor(t.border);
                g.draw(new RoundRectangle2D.Float(s + .5f, s + .5f, w - 1, h - 1, radius * 2f, radius * 2f));
            }
        }
        g.dispose();
    }
}
