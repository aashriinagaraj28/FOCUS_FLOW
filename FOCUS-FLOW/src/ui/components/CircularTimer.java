package ui.components;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import javax.swing.JComponent;
import manager.ThemeManager;
import manager.ThemeManager.Theme;
import model.PlantType;

/** Large circular countdown with the growing plant drawn inside the ring. */
public class CircularTimer extends JComponent {
    private double progress;
    private String timeText = "25:00", subtitle = "";
    private PlantType plant = PlantType.SUNFLOWER;
    private int stage;
    private double sway;

    public CircularTimer() { setOpaque(false); }

    public void setData(double progress, String timeText, PlantType plant, int stage, String subtitle) {
        this.progress = progress; this.timeText = timeText; this.plant = plant; this.stage = stage; this.subtitle = subtitle;
        repaint();
    }

    public void setSway(double deg) { sway = deg; }

    @Override public Dimension getPreferredSize() { return new Dimension(360, 360); }
    @Override public Dimension getMinimumSize() { return new Dimension(200, 200); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        Theme t = ThemeManager.t();
        int w = getWidth(), h = getHeight();
        int d = Math.min(w, h) - 24;
        if (d < 80) { g.dispose(); return; }
        double cx = w / 2.0, cy = h / 2.0, r = d / 2.0;
        float sw = Math.max(8f, d / 32f);

        // soft glow + garden disc
        g.setColor(Fx.alpha(t.accent, 22));
        g.fill(new Ellipse2D.Double(cx - r - 6, cy - r - 6, d + 12, d + 12));
        g.setPaint(new GradientPaint(0, (float) (cy - r), t.gardenTop, 0, (float) (cy + r), t.gardenBottom));
        g.fill(new Ellipse2D.Double(cx - r + sw, cy - r + sw, d - 2 * sw, d - 2 * sw));

        // track + progress arc
        g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Fx.alpha(t.muted, 55));
        g.draw(new Ellipse2D.Double(cx - r + sw / 2, cy - r + sw / 2, d - sw, d - sw));
        if (progress > 0) {
            g.setColor(t.accent);
            g.draw(new Arc2D.Double(cx - r + sw / 2, cy - r + sw / 2, d - sw, d - sw, 90, -360 * Math.min(1, progress), Arc2D.OPEN));
        }

        // plant
        double ph = d * 0.62;
        PlantRenderer.paint(g, plant, stage, cx - ph / 2, cy - d * 0.46, ph, ph, sway);

        // time + stage text
        g.setColor(t.text);
        g.setFont(Fx.font(Math.max(16f, d * 0.115f), Font.BOLD));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(timeText, (float) (cx - fm.stringWidth(timeText) / 2.0), (float) (cy + d * 0.28 + fm.getAscent() / 2.0 - fm.getHeight() / 4.0));
        g.setColor(t.muted);
        g.setFont(Fx.font(Math.max(10f, d * 0.03f), Font.BOLD));
        fm = g.getFontMetrics();
        g.drawString(subtitle, (float) (cx - fm.stringWidth(subtitle) / 2.0), (float) (cy + d * 0.385));
        g.dispose();
    }
}
