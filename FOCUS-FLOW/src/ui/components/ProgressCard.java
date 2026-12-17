package ui.components;

import java.awt.*;
import javax.swing.JComponent;
import javax.swing.JPanel;
import manager.ThemeManager;
import manager.ThemeManager.Role;

/** Summary card: icon, title, big value, subtitle and optional progress bar. */
public class ProgressCard extends RoundedPanel {
    private final ThemedLabel title, value, subtitle;
    private final ThemedProgressBar bar = new ThemedProgressBar();
    private final Icons.Type icon;
    private Color tint;

    public ProgressCard(String titleText, Icons.Type icon) {
        super(Role.CARD, 22, true);
        pad(16);
        this.icon = icon;
        title = new ThemedLabel(titleText, 13, true, ThemedLabel.Kind.MUTED);
        value = new ThemedLabel("0", 30, true);
        subtitle = new ThemedLabel(" ", 12, false, ThemedLabel.Kind.MUTED);
        JPanel text = Fx.panel(new BorderLayout(0, 2));
        text.add(title, BorderLayout.NORTH);
        text.add(value, BorderLayout.CENTER);
        JPanel south = Fx.panel(new BorderLayout(0, 6));
        south.add(subtitle, BorderLayout.NORTH);
        south.add(bar, BorderLayout.SOUTH);
        JComponent badge = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(44, 44); }
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Fx.aa(g);
                Color c = tint != null ? tint : ThemeManager.t().accent;
                g.setColor(Fx.alpha(c, 40));
                g.fillOval(0, 0, 44, 44);
                Icons.draw(g, ProgressCard.this.icon, 11, 11, 22, c);
                g.dispose();
            }
        };
        JPanel top = Fx.panel(new BorderLayout(10, 0));
        top.add(text, BorderLayout.CENTER);
        top.add(badge, BorderLayout.EAST);
        add(top, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        bar.setVisible(false);
    }

    public ProgressCard tint(Color c) { tint = c; bar.setColor(c); return this; }
    public void setValue(String v) { value.setText(v); }
    public void setSubtitle(String s) { subtitle.setText(s == null || s.isEmpty() ? " " : s); }
    public void setProgress(int pct) { bar.setVisible(pct >= 0); if (pct >= 0) bar.setValue(pct); }
}
