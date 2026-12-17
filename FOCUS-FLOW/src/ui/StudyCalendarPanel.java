package ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import manager.StudyManager;
import manager.ThemeManager;
import manager.ThemeManager.Role;
import manager.ThemeManager.Theme;
import model.StudyTask;
import ui.components.*;

public class StudyCalendarPanel extends RoundedPanel implements Refreshable {
    private static final int CHIP_H = 19, CHIP_GAP = 3;
    private final StudyManager sm;
    private final MonthGrid grid;
    private final ThemedLabel monthLabel = new ThemedLabel("", 26, true);
    private final ThemedLabel summary = new ThemedLabel("", 13, false, ThemedLabel.Kind.MUTED);
    private final JPanel details = Fx.panel(new BorderLayout(0, 12));
    private LocalDate selected = LocalDate.now();

    public StudyCalendarPanel(StudyManager sm) {
        super(Role.BG, 0, false, new BorderLayout(0, 16));
        this.sm = sm;
        setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));

        grid = new MonthGrid(new MonthGrid.Delegate() {
            @Override public void paintCell(Graphics2D g, LocalDate d, int w, int h) { paintTasks(g, d, w, h); }
            @Override public void cellClicked(LocalDate d, int w, int h, Point p) { onCellClicked(d, h, p); }
        });
        grid.setSelected(selected);

        RoundedButton prev = new RoundedButton("<", RoundedButton.Style.SECONDARY).size(16, 0, 40);
        RoundedButton next = new RoundedButton(">", RoundedButton.Style.SECONDARY).size(16, 0, 40);
        RoundedButton today = new RoundedButton("Today", RoundedButton.Style.SECONDARY).size(13, 18, 40);
        prev.addActionListener(e -> shiftMonth(-1));
        next.addActionListener(e -> shiftMonth(1));
        today.addActionListener(e -> { selected = LocalDate.now(); grid.setMonth(YearMonth.now()); grid.setSelected(selected); refresh(); });

        JPanel titles = Fx.panel(new BorderLayout(0, 2));
        JPanel nameRow = Fx.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        nameRow.add(new ThemedLabel("Study Planner", 30, true));
        titles.add(nameRow, BorderLayout.NORTH);
        titles.add(summary, BorderLayout.CENTER);
        JPanel nav = Fx.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.add(today); nav.add(prev);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        monthLabel.setPreferredSize(new Dimension(220, 40));
        nav.add(monthLabel); nav.add(next);
        JPanel head = Fx.panel(new BorderLayout(20, 0));
        head.add(titles, BorderLayout.CENTER);
        head.add(nav, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        RoundedPanel calCard = new RoundedPanel(Role.CARD, 26, true);
        calCard.pad(16);
        calCard.add(grid, BorderLayout.CENTER);

        RoundedPanel side = new RoundedPanel(Role.CARD, 26, true);
        side.pad(18);
        side.setPreferredSize(new Dimension(330, 0));
        side.add(details, BorderLayout.CENTER);

        JPanel center = Fx.panel(new BorderLayout(16, 0));
        center.add(calCard, BorderLayout.CENTER);
        center.add(side, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
        sm.addListener(this::refresh);
        refresh();
    }

    private void shiftMonth(int delta) {
        grid.setMonth(grid.getMonth().plusMonths(delta));
        refresh();
    }

    // ---- calendar cell painting / clicks -----------------------------------------------
    private int visibleChips(int h, int n) {
        int cap = (h - MonthGrid.NUM_H - 4) / (CHIP_H + CHIP_GAP);
        if (cap <= 0) return 0;
        return n <= cap ? n : Math.max(cap - 1, 0);
    }

    private void paintTasks(Graphics2D g, LocalDate d, int w, int h) {
        Theme t = ThemeManager.t();
        List<StudyTask> tasks = sm.forDate(d);
        int shown = visibleChips(h, tasks.size());
        g.setFont(Fx.font(11, Font.BOLD));
        FontMetrics fm = g.getFontMetrics();
        int y = MonthGrid.NUM_H;
        for (int i = 0; i < shown; i++) {
            StudyTask task = tasks.get(i);
            Color c = Fx.subjectColor(task.getSubject());
            float a = task.isCompleted() ? 0.14f : 0.30f;
            g.setColor(Fx.blend(t.dark ? t.card : t.input, c, a));
            g.fill(new RoundRectangle2D.Float(6, y, w - 12, CHIP_H, 10, 10));
            g.setColor(task.isCompleted() ? Fx.alpha(c, 120) : c);
            g.fill(new RoundRectangle2D.Float(6, y, 5, CHIP_H, 5, 5));
            g.setColor(task.isCompleted() ? t.muted : t.text);
            String label = Fx.clip(fm, task.getTitle(), w - 34);
            g.drawString(label, 16, y + (CHIP_H - fm.getHeight()) / 2 + fm.getAscent());
            if (task.isCompleted()) {
                int lw = fm.stringWidth(label);
                g.drawLine(16, y + CHIP_H / 2, 16 + lw, y + CHIP_H / 2);
            }
            y += CHIP_H + CHIP_GAP;
        }
        if (tasks.size() > shown) {
            g.setColor(t.muted);
            g.drawString("+" + (tasks.size() - shown) + " more", 10, y + fm.getAscent() + 1);
        }
    }

    private void onCellClicked(LocalDate d, int h, Point p) {
        selected = d;
        List<StudyTask> tasks = sm.forDate(d);
        int shown = visibleChips(h, tasks.size());
        int idx = (p.y - MonthGrid.NUM_H) / (CHIP_H + CHIP_GAP);
        refresh();
        if (p.y >= MonthGrid.NUM_H && idx >= 0 && idx < shown) TaskDialog.open(this, sm, tasks.get(idx), d);
        else TaskDialog.open(this, sm, null, d);
    }

    // ---- refresh ----------------------------------------------------------------------
    @Override public void refresh() {
        YearMonth m = grid.getMonth();
        monthLabel.setText(m.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + m.getYear());
        int pending = 0, done = 0;
        for (StudyTask t : sm.all()) {
            if (YearMonth.from(t.getDate()).equals(m)) { if (t.isCompleted()) done++; else pending++; }
        }
        summary.setText("This month: " + pending + " pending  -  " + done + " completed.  Click a date to add a task, click a task to edit it.");
        grid.setSelected(selected != null && YearMonth.from(selected).equals(m) ? selected : null);
        grid.repaint();
        buildDetails();
    }

    private void buildDetails() {
        details.removeAll();
        LocalDate d = selected == null ? LocalDate.now() : selected;
        List<StudyTask> tasks = sm.forDate(d);
        int done = sm.completedCount(d);
        JPanel head = Fx.panel(new BorderLayout(0, 2));
        head.add(new ThemedLabel(d.format(DateTimeFormatter.ofPattern("EEEE")), 13, true, ThemedLabel.Kind.ACCENT), BorderLayout.NORTH);
        head.add(new ThemedLabel(d.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")), 20, true), BorderLayout.CENTER);
        head.add(new ThemedLabel((tasks.size() - done) + " pending  -  " + done + " completed", 13, false, ThemedLabel.Kind.MUTED), BorderLayout.SOUTH);
        details.add(head, BorderLayout.NORTH);

        ResponsiveGrid list = new ResponsiveGrid(10000, 8, 0);
        if (tasks.isEmpty()) {
            list.add(new ThemedLabel("No tasks for this day.", 14, false, ThemedLabel.Kind.MUTED));
        }
        for (StudyTask t : tasks) list.add(taskRow(t));
        details.add(Fx.vscroll(list), BorderLayout.CENTER);

        RoundedButton add = new RoundedButton("Add task", RoundedButton.Style.PRIMARY).icon(Icons.Type.PLUS);
        add.addActionListener(e -> TaskDialog.open(this, sm, null, d));
        details.add(add, BorderLayout.SOUTH);
        details.revalidate();
        details.repaint();
    }

    private JComponent taskRow(StudyTask t) {
        Color c = Fx.subjectColor(t.getSubject());
        RoundedPanel row = new RoundedPanel(Role.SOFT, 16, false, new BorderLayout(8, 0)) {
            @Override protected void paintComponent(Graphics g0) {
                super.paintComponent(g0);
                Graphics2D g = (Graphics2D) g0.create();
                Fx.aa(g);
                g.setColor(c);
                g.fill(new RoundRectangle2D.Float(0, 10, 5, getHeight() - 20, 5, 5));
                g.dispose();
            }
        };
        row.pad(8);
        row.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 6));
        row.add(new ThemedCheck(t.isCompleted(), () -> sm.setCompleted(t, !t.isCompleted())), BorderLayout.WEST);
        JPanel txt = Fx.panel(new BorderLayout());
        ThemedLabel title = new ThemedLabel(t.getTitle(), 14, true);
        title.setStrike(t.isCompleted());
        if (t.isCompleted()) title.setKind(ThemedLabel.Kind.MUTED);
        txt.add(title, BorderLayout.NORTH);
        String sub = t.getSubject() + (t.getStartTime().isEmpty() ? "" : "  -  " + t.getStartTime());
        txt.add(new ThemedLabel(sub, 12, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
        if (!t.getNotes().isEmpty()) {
            String n = t.getNotes().replace('\n', ' ');
            txt.add(new ThemedLabel(n.length() > 40 ? n.substring(0, 40) + "..." : n, 11, false, ThemedLabel.Kind.MUTED), BorderLayout.SOUTH);
        }
        row.add(txt, BorderLayout.CENTER);
        JPanel btns = Fx.panel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        RoundedButton edit = new RoundedButton("", RoundedButton.Style.GHOST).icon(Icons.Type.EDIT).size(13, 0, 30);
        RoundedButton del = new RoundedButton("", RoundedButton.Style.GHOST).icon(Icons.Type.TRASH).size(13, 0, 30);
        edit.setToolTipText("Edit task");
        del.setToolTipText("Delete task");
        edit.addActionListener(e -> TaskDialog.open(this, sm, t, t.getDate()));
        del.addActionListener(e -> {
            if (ThemedDialog.confirm(this, "Delete task", "Delete \"" + t.getTitle() + "\"?", "Delete")) sm.delete(t);
        });
        btns.add(edit); btns.add(del);
        row.add(btns, BorderLayout.EAST);
        return row;
    }
}
