package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import manager.ThemeManager;

/** Animated rounded progress bar. */
public class ThemedProgressBar extends JComponent {
    private int target, shown;
    private Color color;
    private final javax.swing.Timer anim;

    public ThemedProgressBar() {
        setOpaque(false);
        anim = new javax.swing.Timer(15, e -> {
            if (shown == target) { ((javax.swing.Timer) e.getSource()).stop(); return; }
            shown += Integer.signum(target - shown) * Math.max(1, Math.abs(target - shown) / 6);
            repaint();
        });
    }

    private boolean first = true;

    public void setValue(int v) {
        target = Math.max(0, Math.min(100, v));
        if (first) { first = false; shown = target; repaint(); return; }
        if (!anim.isRunning()) anim.start();
    }

    public int getValue() { return target; }
    public void setColor(Color c) { color = c; repaint(); }

    @Override public Dimension getPreferredSize() { return new Dimension(120, 10); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        int w = getWidth(), h = Math.min(getHeight(), 10), y = (getHeight() - h) / 2;
        g.setColor(Fx.alpha(ThemeManager.t().muted, 60));
        g.fill(new RoundRectangle2D.Float(0, y, w, h, h, h));
        int fw = (int) Math.round(w * shown / 100.0);
        if (fw > 0) {
            Color c = color != null ? color : ThemeManager.t().accent;
            g.setPaint(new GradientPaint(0, 0, Fx.shade(c, 0.15f), w, 0, c));
            g.fill(new RoundRectangle2D.Float(0, y, Math.max(fw, h), h, h, h));
        }
        g.dispose();
    }
}
