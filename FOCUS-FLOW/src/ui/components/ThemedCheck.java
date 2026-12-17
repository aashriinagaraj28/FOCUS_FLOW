package ui.components;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import manager.ThemeManager;
import manager.ThemeManager.Theme;

/** Round check toggle. */
public class ThemedCheck extends JComponent {
    private boolean selected;
    private Runnable onToggle;

    public ThemedCheck(boolean selected, Runnable onToggle) {
        this.selected = selected; this.onToggle = onToggle;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent e) {
                if (!contains(e.getPoint())) return;
                ThemedCheck.this.selected = !ThemedCheck.this.selected;
                repaint();
                if (ThemedCheck.this.onToggle != null) ThemedCheck.this.onToggle.run();
            }
        });
    }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean b) { selected = b; repaint(); }
    @Override public Dimension getPreferredSize() { return new Dimension(26, 26); }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        Theme t = ThemeManager.t();
        int s = 22, x = (getWidth() - s) / 2, y = (getHeight() - s) / 2;
        if (selected) {
            g.setColor(t.accent);
            g.fill(new RoundRectangle2D.Float(x, y, s, s, 9, 9));
            Icons.draw(g, Icons.Type.CHECK, x + 3, y + 3, s - 6, t.onAccent);
        } else {
            g.setColor(t.input);
            g.fill(new RoundRectangle2D.Float(x, y, s, s, 9, 9));
            g.setColor(t.border);
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Float(x + 1, y + 1, s - 2, s - 2, 9, 9));
        }
        g.dispose();
    }
}
