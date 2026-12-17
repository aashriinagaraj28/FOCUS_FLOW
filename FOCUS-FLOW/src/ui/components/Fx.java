package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import manager.ThemeManager;
import model.Assignment;

/** Shared drawing and Swing helpers. */
public final class Fx {
    private static final String FAMILY;
    static {
        String[] pref = {"Segoe UI", "SF Pro Display", "Helvetica Neue", "Inter", "Roboto", "Ubuntu", "Noto Sans", "Arial"};
        Set<String> available = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        String chosen = Font.SANS_SERIF;
        for (String p : pref) if (available.contains(p)) { chosen = p; break; }
        FAMILY = chosen;
    }

    private static final Color[] SUBJECT_COLORS = {
        new Color(94, 140, 211), new Color(226, 120, 140), new Color(236, 160, 70), new Color(110, 176, 120),
        new Color(160, 120, 210), new Color(64, 168, 176), new Color(214, 110, 80), new Color(150, 160, 70)
    };

    private Fx() { }

    public static Font font(float size, int style) { return new Font(FAMILY, style, 12).deriveFont(style, size); }

    public static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a))); }

    public static Color blend(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                         Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                         Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** amt &lt; 0 darkens, amt &gt; 0 lightens. */
    public static Color shade(Color c, float amt) {
        return amt < 0 ? blend(c, Color.BLACK, -amt) : blend(c, Color.WHITE, amt);
    }

    public static Color subjectColor(String subject) {
        int h = subject == null ? 0 : subject.trim().toLowerCase().hashCode() & 0x7fffffff;
        return SUBJECT_COLORS[h % SUBJECT_COLORS.length];
    }

    public static Color priorityColor(Assignment.Priority p) {
        switch (p) {
            case HIGH: return new Color(226, 84, 76);
            case MEDIUM: return new Color(240, 160, 48);
            default: return new Color(76, 175, 106);
        }
    }

    /** Soft layered shadow drawn around the given rounded rectangle. */
    public static void shadow(Graphics2D g, int x, int y, int w, int h, int radius, int size) {
        for (int i = size; i >= 1; i--) {
            g.setColor(new Color(0, 0, 0, 3));
            g.fill(new RoundRectangle2D.Float(x - i, y - i + 3, w + 2 * i, h + 2 * i, (radius + i) * 2f, (radius + i) * 2f));
        }
    }

    public static JPanel panel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static String esc(String s) { return s == null ? "" : s; }

    public static String clip(FontMetrics fm, String s, int maxW) {
        if (fm.stringWidth(s) <= maxW) return s;
        String ell = "...";
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n) + ell) > maxW) n--;
        return n <= 0 ? "" : s.substring(0, n) + ell;
    }

    public static String duration(long sec) {
        long h = sec / 3600, m = (sec % 3600) / 60, s = sec % 60;
        if (h > 0) return h + "h " + m + "m";
        if (m > 0) return m + "m";
        return s + "s";
    }

    /** Vertical scroll pane that follows the viewport width. */
    public static JScrollPane vscroll(JComponent content) {
        ScrollContent wrap = new ScrollContent();
        wrap.add(content, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                                         ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return styleScroll(sp);
    }

    public static JScrollPane styleScroll(JScrollPane sp) {
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        sp.setBorder(null);
        sp.setViewportBorder(null);
        JScrollBar bar = sp.getVerticalScrollBar();
        bar.setUI(new ThinScrollUI());
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(10, 0));
        bar.setUnitIncrement(18);
        return sp;
    }

    private static class ScrollContent extends JPanel implements Scrollable {
        ScrollContent() { super(new BorderLayout()); setOpaque(false); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 90; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static class ThinScrollUI extends BasicScrollBarUI {
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        @Override protected void paintThumb(Graphics g0, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(alpha(ThemeManager.t().muted, 120));
            g.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g.dispose();
        }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
    }
}
