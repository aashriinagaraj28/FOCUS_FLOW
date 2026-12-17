package ui.components;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.JComponent;
import manager.ThemeManager;
import manager.ThemeManager.Theme;

/** Custom-painted Sunday-first month grid. A delegate paints each day's content. */
public class MonthGrid extends JComponent {
    public interface Delegate {
        /** Paint inside a w x h cell (origin 0,0). The day number occupies the top NUM_H pixels. */
        void paintCell(Graphics2D g, LocalDate d, int w, int h);
        void cellClicked(LocalDate d, int w, int h, Point local);
    }

    public static final int NUM_H = 30;
    private static final String[] DAYS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    private static final int HEAD = 30, GAP = 6;

    private YearMonth month = YearMonth.now();
    private LocalDate selected, hover;
    private final Delegate delegate;

    public MonthGrid(Delegate delegate) {
        this.delegate = delegate;
        setOpaque(false);
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                LocalDate d = dateAt(e.getPoint());
                if (d == null ? hover != null : !d.equals(hover)) { hover = d; repaint(); }
                setCursor(Cursor.getPredefinedCursor(d != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
            @Override public void mouseExited(MouseEvent e) { hover = null; repaint(); }
            @Override public void mouseReleased(MouseEvent e) {
                LocalDate d = dateAt(e.getPoint());
                if (d == null) return;
                selected = d;
                Rectangle r = rect(d);
                repaint();
                MonthGrid.this.delegate.cellClicked(d, r.width, r.height, new Point(e.getX() - r.x, e.getY() - r.y));
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    @Override public Dimension getPreferredSize() { return new Dimension(380, 340); }
    @Override public Dimension getMinimumSize() { return new Dimension(280, 240); }

    public YearMonth getMonth() { return month; }
    public void setMonth(YearMonth m) { month = m; repaint(); }
    public LocalDate getSelected() { return selected; }
    public void setSelected(LocalDate d) { selected = d; repaint(); }

    private int offset() { return month.atDay(1).getDayOfWeek().getValue() % 7; }
    private int rows() { return (int) Math.ceil((offset() + month.lengthOfMonth()) / 7.0); }

    private Rectangle rect(LocalDate d) {
        int idx = offset() + d.getDayOfMonth() - 1;
        int row = idx / 7, col = idx % 7, rows = rows();
        double cw = (getWidth() - GAP * 6) / 7.0;
        double ch = (getHeight() - HEAD - GAP * (rows - 1)) / (double) rows;
        return new Rectangle((int) Math.round(col * (cw + GAP)), (int) Math.round(HEAD + row * (ch + GAP)), (int) cw, (int) ch);
    }

    private LocalDate dateAt(Point p) {
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate d = month.atDay(day);
            if (rect(d).contains(p)) return d;
        }
        return null;
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Fx.aa(g);
        Theme t = ThemeManager.t();
        double cw = (getWidth() - GAP * 6) / 7.0;
        g.setFont(Fx.font(12, Font.BOLD));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(t.muted);
        for (int i = 0; i < 7; i++) {
            int cx = (int) Math.round(i * (cw + GAP) + cw / 2);
            g.drawString(DAYS[i], cx - fm.stringWidth(DAYS[i]) / 2, HEAD - 10);
        }
        LocalDate today = LocalDate.now();
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate d = month.atDay(day);
            Rectangle r = rect(d);
            Graphics2D c = (Graphics2D) g.create(r.x, r.y, r.width, r.height);
            Fx.aa(c);
            boolean isToday = d.equals(today), isSel = d.equals(selected), isHover = d.equals(hover);
            Color fill = isHover ? Fx.blend(t.input, t.soft, 0.7f) : t.input;
            if (t.dark) fill = isHover ? Fx.blend(t.card, t.soft, 0.8f) : t.card;
            c.setColor(fill);
            c.fill(new RoundRectangle2D.Float(0, 0, r.width, r.height, 18, 18));
            c.setStroke(new BasicStroke(isToday || isSel ? 2f : 1f));
            c.setColor(isToday || isSel ? t.accent : t.border);
            c.draw(new RoundRectangle2D.Float(1, 1, r.width - 2, r.height - 2, 18, 18));
            c.setClip(new RoundRectangle2D.Float(0, 0, r.width, r.height, 18, 18));
            // day number
            c.setFont(Fx.font(13, Font.BOLD));
            FontMetrics f2 = c.getFontMetrics();
            String num = String.valueOf(day);
            if (isToday) {
                c.setColor(t.accent);
                c.fill(new Ellipse2D.Float(6, 5, 24, 24));
                c.setColor(t.onAccent);
                c.drawString(num, 18 - f2.stringWidth(num) / 2, 5 + (24 - f2.getHeight()) / 2 + f2.getAscent());
            } else {
                c.setColor(t.text);
                c.drawString(num, 18 - f2.stringWidth(num) / 2, 5 + (24 - f2.getHeight()) / 2 + f2.getAscent());
            }
            delegate.paintCell(c, d, r.width, r.height);
            c.dispose();
        }
        g.dispose();
    }
}
