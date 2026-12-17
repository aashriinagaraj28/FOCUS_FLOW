package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import manager.ThemeManager;
import manager.ThemeManager.Role;
import manager.ThemeManager.Theme;
import ui.components.*;

public class SettingsPanel extends RoundedPanel implements Refreshable {
    private final ThemeManager tm;
    private final ThemedField nameField = new ThemedField(22, "Your name");
    private final ThemedLabel status = new ThemedLabel(" ", 13, true, ThemedLabel.Kind.ACCENT);

    public SettingsPanel(ThemeManager tm, java.io.File dataFile) {
        super(Role.BG, 0, false, new BorderLayout());
        this.tm = tm;
        JPanel content = Fx.panel(new BorderLayout(0, 18));
        content.setBorder(BorderFactory.createEmptyBorder(26, 28, 28, 28));
        JPanel head = Fx.panel(new BorderLayout(0, 4));
        head.add(new ThemedLabel("Settings", 30, true), BorderLayout.NORTH);
        head.add(new ThemedLabel("Personalize Focus Flow. Changes apply instantly and are saved automatically.", 14, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
        content.add(head, BorderLayout.NORTH);

        JPanel body = Fx.panel(new BorderLayout(0, 18));
        RoundedPanel profile = new RoundedPanel(Role.CARD, 24, true, new BorderLayout(0, 12));
        profile.pad(20);
        profile.add(new ThemedLabel("Profile", 18, true), BorderLayout.NORTH);
        JPanel row = Fx.panel(new BorderLayout(12, 0));
        row.add(nameField, BorderLayout.CENTER);
        RoundedButton save = new RoundedButton("Save name", RoundedButton.Style.PRIMARY);
        row.add(save, BorderLayout.EAST);
        JPanel pb = Fx.panel(new BorderLayout(0, 8));
        pb.add(new ThemedLabel("DISPLAY NAME", 12, true, ThemedLabel.Kind.MUTED), BorderLayout.NORTH);
        pb.add(row, BorderLayout.CENTER);
        pb.add(status, BorderLayout.SOUTH);
        profile.add(pb, BorderLayout.CENTER);
        Runnable saveName = () -> {
            String n = nameField.getText().trim();
            if (n.isEmpty()) { status.setKind(ThemedLabel.Kind.DANGER); status.setText("Please enter a name."); return; }
            if (n.length() > 30) n = n.substring(0, 30);
            tm.setDisplayName(n);
            status.setKind(ThemedLabel.Kind.ACCENT);
            status.setText("Saved. Welcome, " + n + "!");
        };
        save.addActionListener(e -> saveName.run());
        nameField.addActionListener(e -> saveName.run());

        RoundedPanel themes = new RoundedPanel(Role.CARD, 24, true, new BorderLayout(0, 14));
        themes.pad(20);
        themes.add(new ThemedLabel("Theme", 18, true), BorderLayout.NORTH);
        ResponsiveGrid grid = new ResponsiveGrid(200, 16, 150);
        for (Theme t : ThemeManager.THEMES) grid.add(new ThemeCard(t));
        themes.add(grid, BorderLayout.CENTER);

        RoundedPanel about = new RoundedPanel(Role.CARD, 24, true, new BorderLayout(0, 6));
        about.pad(20);
        about.add(new ThemedLabel("Your data", 18, true), BorderLayout.NORTH);
        ThemedTextArea ta = new ThemedTextArea(2, 40, true);
        ta.setText("Everything is stored locally with Java Serialization in:\n" + dataFile.getAbsolutePath());
        about.add(ta, BorderLayout.CENTER);

        JPanel top = Fx.panel(new BorderLayout(0, 18));
        top.add(profile, BorderLayout.NORTH);
        top.add(themes, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);
        body.add(about, BorderLayout.CENTER);
        JPanel aboutWrap = Fx.panel(new BorderLayout());
        aboutWrap.add(about, BorderLayout.NORTH);
        body.removeAll();
        body.add(top, BorderLayout.NORTH);
        body.add(aboutWrap, BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);
        add(Fx.vscroll(content), BorderLayout.CENTER);
        refresh();
    }

    @Override public void refresh() {
        if (!nameField.hasFocus()) nameField.setText(tm.getDisplayName());
    }

    /** Mini preview of a theme; clicking applies it immediately. */
    private class ThemeCard extends JComponent {
        private final Theme theme;
        private boolean hover;

        ThemeCard(Theme t) {
            theme = t;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { if (contains(e.getPoint())) tm.setTheme(theme); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Fx.aa(g);
            Theme cur = ThemeManager.t();
            boolean sel = cur == theme;
            int w = getWidth(), h = getHeight();
            g.setColor(sel ? cur.accent : hover ? Fx.alpha(cur.accent, 110) : cur.border);
            g.fill(new RoundRectangle2D.Float(0, 0, w, h, 24, 24));
            int b = sel ? 3 : 1;
            RoundRectangle2D inner = new RoundRectangle2D.Float(b, b, w - 2 * b, h - 2 * b, 22, 22);
            g.setColor(theme.bg);
            g.fill(inner);
            g.clip(inner);
            int pw = 38;
            g.setColor(theme.sidebar);
            g.fillRect(b, b, pw, h);
            for (int i = 0; i < 4; i++) {
                g.setColor(i == 0 ? theme.accent : Fx.alpha(theme.muted, 120));
                g.fill(new RoundRectangle2D.Float(b + 8, b + 12 + i * 14, pw - 16, 8, 8, 8));
            }
            g.setColor(theme.card);
            g.fill(new RoundRectangle2D.Float(b + pw + 10, b + 10, w - pw - 2 * b - 20, 40, 12, 12));
            g.setColor(theme.accent);
            g.fill(new RoundRectangle2D.Float(b + pw + 18, b + 22, 46, 8, 8, 8));
            g.setColor(theme.soft);
            g.fill(new RoundRectangle2D.Float(b + pw + 10, b + 58, (w - pw - 2 * b - 26) / 2f, 34, 12, 12));
            g.setColor(theme.gardenBottom);
            g.fill(new RoundRectangle2D.Float(b + pw + 16 + (w - pw - 2 * b - 26) / 2f, b + 58, (w - pw - 2 * b - 26) / 2f, 34, 12, 12));
            g.setClip(null);
            g.setColor(theme.text);
            g.setFont(Fx.font(14, Font.BOLD));
            g.drawString(theme.name, 52, h - 16);
            if (sel) {
                g.setColor(theme.accent);
                g.fillOval(w - 34, h - 34, 22, 22);
                Icons.draw(g, Icons.Type.CHECK, w - 31, h - 31, 16, theme.onAccent);
            }
            g.dispose();
        }
    }
}
