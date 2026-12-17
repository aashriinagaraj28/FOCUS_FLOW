package ui.components;

import java.awt.*;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Grid whose column count adapts to the available width. */
public class ResponsiveGrid extends JPanel {
    private final int minCellW, gap, cellH;
    private int lastNeed = -1;

    /** @param cellH fixed row height, or 0 to use the tallest preferred height in each row. */
    public ResponsiveGrid(int minCellW, int gap, int cellH) {
        this.minCellW = minCellW; this.gap = gap; this.cellH = cellH;
        setOpaque(false);
        setLayout(new LayoutManager() {
            public void addLayoutComponent(String n, Component c) { }
            public void removeLayoutComponent(Component c) { }
            public Dimension preferredLayoutSize(Container p) {
                int w = p.getWidth() > 0 ? p.getWidth() : 1000;
                return new Dimension(Math.min(minCellW, 320), compute(p, w, false));
            }
            public Dimension minimumLayoutSize(Container p) { return new Dimension(Math.min(minCellW, 200), 10); }
            public void layoutContainer(Container p) {
                int need = compute(p, p.getWidth(), true);
                if (need != lastNeed) {
                    lastNeed = need;
                    SwingUtilities.invokeLater(p::revalidate);
                }
            }
        });
    }

    private int compute(Container p, int width, boolean place) {
        Insets in = p.getInsets();
        int avail = Math.max(1, width - in.left - in.right);
        int n = p.getComponentCount();
        if (n == 0) return in.top + in.bottom;
        int cols = Math.max(1, Math.min(n, (avail + gap) / (minCellW + gap)));
        int cw = (avail - gap * (cols - 1)) / cols;
        int y = in.top;
        for (int i = 0; i < n; i += cols) {
            int rowH = cellH;
            if (rowH <= 0) {
                for (int j = i; j < Math.min(n, i + cols); j++) {
                    p.getComponent(j).setSize(cw, 10);
                    rowH = Math.max(rowH, p.getComponent(j).getPreferredSize().height);
                }
            }
            if (place) {
                for (int j = i; j < Math.min(n, i + cols); j++)
                    p.getComponent(j).setBounds(in.left + (j - i) * (cw + gap), y, cw, rowH);
            }
            y += rowH + gap;
        }
        return y - gap + in.bottom;
    }
}
