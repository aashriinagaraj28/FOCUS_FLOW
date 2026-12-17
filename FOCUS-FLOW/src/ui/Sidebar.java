package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import manager.ThemeManager;
import manager.ThemeManager.Role;
import manager.ThemeManager.Theme;
import ui.components.*;

/** Permanent left navigation. */
public class Sidebar extends RoundedPanel {
    private final NavButton[] buttons;
    private int selected = 0;

    public Sidebar(String[] names, Icons.Type[] icons, IntConsumer onSelect, ThemeManager tm) {
        super(Role.SIDEBAR, 0, false, new BorderLayout(0, 16));
        setBorder(new EmptyBorder(26, 18, 22, 18));
        setPreferredSize(new Dimension(250, 0));

        JComponent logo = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(200, 48); }
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Fx.aa(g);
                Theme t = ThemeManager.t();
                g.setColor(t.accent);
                g.fillOval(4, 2, 42, 42);
                Icons.draw(g, Icons.Type.LEAF, 13, 11, 24, t.onAccent);
                g.setColor(t.text);
                g.setFont(Fx.font(20, Font.BOLD));
                g.drawString("Focus Flow", 58, 21);
                g.setColor(t.muted);
                g.setFont(Fx.font(12, Font.PLAIN));
                g.drawString("Grow while you study", 58, 38);
                g.dispose();
            }
        };
        add(logo, BorderLayout.NORTH);

        JPanel nav = Fx.panel(new GridLayout(names.length, 1, 0, 8));
        buttons = new NavButton[names.length];
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            buttons[i] = new NavButton(names[i], icons[i], () -> { setSelected(idx); onSelect.accept(idx); });
            nav.add(buttons[i]);
        }
        JPanel navWrap = Fx.panel(new BorderLayout());
        navWrap.add(nav, BorderLayout.NORTH);
        add(navWrap, BorderLayout.CENTER);

        JComponent user = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(200, 62); }
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Fx.aa(g);
                Theme t = ThemeManager.t();
                g.setColor(Fx.alpha(t.card, t.dark ? 255 : 200));
                g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 22, 22));
                String name = tm.getDisplayName();
                g.setColor(t.accent);
                g.fillOval(10, 11, 40, 40);
                g.setColor(t.onAccent);
                g.setFont(Fx.font(18, Font.BOLD));
                String ini = name.substring(0, 1).toUpperCase();
                g.drawString(ini, 30 - g.getFontMetrics().stringWidth(ini) / 2, 37);
                g.setColor(t.text);
                g.setFont(Fx.font(14, Font.BOLD));
                g.drawString(Fx.clip(g.getFontMetrics(), name, getWidth() - 70), 60, 28);
                g.setColor(t.muted);
                g.setFont(Fx.font(11, Font.PLAIN));
                g.drawString("Keep growing", 60, 44);
                g.dispose();
            }
        };
        add(user, BorderLayout.SOUTH);
    }

    public void setSelected(int i) {
        selected = i;
        for (NavButton b : buttons) b.repaint();
    }

    private class NavButton extends JComponent {
        private final String text;
        private final Icons.Type icon;
        private float hover, target;
        private final javax.swing.Timer anim;

        NavButton(String text, Icons.Type icon, Runnable action) {
            this.text = text; this.icon = icon;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(true);
            anim = new javax.swing.Timer(16, e -> {
                hover += (target - hover) * 0.3f;
                if (Math.abs(target - hover) < 0.02f) { hover = target; ((javax.swing.Timer) e.getSource()).stop(); }
                repaint();
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { target = 1; anim.start(); }
                @Override public void mouseExited(MouseEvent e) { target = 0; anim.start(); }
                @Override public void mouseReleased(MouseEvent e) { if (contains(e.getPoint())) action.run(); }
            });
            registerKeyboardAction(e -> action.run(), KeyStroke.getKeyStroke("SPACE"), WHEN_FOCUSED);
        }

        @Override public Dimension getPreferredSize() { return new Dimension(200, 50); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Fx.aa(g);
            Theme t = ThemeManager.t();
            boolean sel = buttons[selected] == this;
            int w = getWidth(), h = getHeight();
            Color fg = t.text;
            if (sel) {
                g.setColor(t.accent);
                g.fill(new RoundRectangle2D.Float(0, 0, w, h, 26, 26));
                fg = t.onAccent;
            } else if (hover > 0.01f) {
                g.setColor(Fx.alpha(t.card, (int) (hover * (t.dark ? 200 : 170))));
                g.fill(new RoundRectangle2D.Float(0, 0, w, h, 26, 26));
            }
            Icons.draw(g, icon, 18 + hover * 2, (h - 22) / 2.0, 22, fg);
            g.setColor(fg);
            g.setFont(Fx.font(15, sel ? Font.BOLD : Font.PLAIN));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, 54 + hover * 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
