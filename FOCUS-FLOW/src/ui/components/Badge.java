package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/** Small coloured pill used for countdowns and priorities. */
public class Badge extends JComponent {
    private String text;
    private Color color;

    public Badge(String text, Color color) {
        this.text = text; this.color = color;
        setOpaque(false);
        setFont(Fx.font(12, Font.BOLD));
    }

    public void set(String text, Color color) { this.text = text; this.color = color; revalidate(); repaint(); }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 22, 26);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        g.setColor(Fx.alpha(color, 38));
        g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
        g.setColor(color);
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
    }
}
