package ui.components;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import manager.ThemeManager;
import manager.ThemeManager.Theme;

/** Draggable 0-100 slider for assignment progress. */
public class ProgressSlider extends JComponent {
    private int value;
    private Runnable onChange;

    public ProgressSlider(int value) {
        this.value = value;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { set(e.getX()); }
            @Override public void mouseDragged(MouseEvent e) { set(e.getX()); }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private void set(int x) {
        int pad = 12;
        int v = (int) Math.round((x - pad) * 100.0 / Math.max(1, getWidth() - 2 * pad));
        setValue(v);
    }

    public int getValue() { return value; }
    public void setOnChange(Runnable r) { onChange = r; }

    public void setValue(int v) {
        v = Math.max(0, Math.min(100, v));
        if (v == value) return;
        value = v;
        repaint();
        if (onChange != null) onChange.run();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(200, 30); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        Theme t = ThemeManager.t();
        int pad = 12, w = getWidth() - 2 * pad, cy = getHeight() / 2;
        g.setColor(Fx.alpha(t.muted, 70));
        g.fill(new RoundRectangle2D.Float(pad, cy - 4, w, 8, 8, 8));
        int fw = (int) (w * value / 100.0);
        g.setColor(t.accent);
        g.fill(new RoundRectangle2D.Float(pad, cy - 4, Math.max(8, fw), 8, 8, 8));
        g.setColor(t.card);
        g.fill(new Ellipse2D.Float(pad + fw - 11, cy - 11, 22, 22));
        g.setColor(t.accent);
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Float(pad + fw - 10, cy - 10, 20, 20));
        g.dispose();
    }
}
