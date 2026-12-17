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
import manager.AssignmentManager;
import manager.ThemeManager;
import manager.ThemeManager.Role;
import manager.ThemeManager.Theme;
import model.Assignment;
import ui.components.*;

public class AssignmentCalendarPanel extends RoundedPanel implements Refreshable {
    private static final Color RED = new Color(226, 84, 76), ORANGE = new Color(240, 160, 48), GREEN = new Color(76, 175, 106);
    private final AssignmentManager am;
    private final MonthGrid grid;
    private final ThemedLabel monthLabel = new ThemedLabel("", 18, true);
    private final JPanel statsRow = Fx.panel(new BorderLayout());
    private final JPanel listHolder = Fx.panel(new BorderLayout());

    public AssignmentCalendarPanel(AssignmentManager am) {
        super(Role.BG, 0, false, new BorderLayout(0, 16));
        this.am = am;
        setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));

        JPanel head = Fx.panel(new BorderLayout(20, 0));
        JPanel titles = Fx.panel(new BorderLayout(0, 4));
        titles.add(new ThemedLabel("Assignment Calendar", 30, true), BorderLayout.NORTH);
        titles.add(new ThemedLabel("Track deadlines, priorities and progress. Click a date to add an assignment.", 14, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
        RoundedButton add = new RoundedButton("New assignment", RoundedButton.Style.PRIMARY).icon(Icons.Type.PLUS);
        add.addActionListener(e -> AssignmentDialog.open(this, am, null, LocalDate.now()));
        JPanel addWrap = Fx.panel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        addWrap.add(add);
        head.add(titles, BorderLayout.CENTER);
        head.add(addWrap, BorderLayout.EAST);

        JPanel top = Fx.panel(new BorderLayout(0, 16));
        top.add(head, BorderLayout.NORTH);
        top.add(statsRow, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        grid = new MonthGrid(new MonthGrid.Delegate() {
            @Override public void paintCell(Graphics2D g, LocalDate d, int w, int h) { paintDots(g, d, w, h); }
            @Override public void cellClicked(LocalDate d, int w, int h, Point p) {
                AssignmentDialog.open(AssignmentCalendarPanel.this, AssignmentCalendarPanel.this.am, null, d);
            }
        });
        RoundedButton prev = new RoundedButton("<", RoundedButton.Style.SECONDARY).size(15, 0, 36);
        RoundedButton next = new RoundedButton(">", RoundedButton.Style.SECONDARY).size(15, 0, 36);
        prev.addActionListener(e -> { grid.setMonth(grid.getMonth().minusMonths(1)); refresh(); });
        next.addActionListener(e -> { grid.setMonth(grid.getMonth().plusMonths(1)); refresh(); });
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);

        RoundedPanel calCard = new RoundedPanel(Role.CARD, 26, true, new BorderLayout(0, 10));
        calCard.pad(16);
        JPanel mh = Fx.panel(new BorderLayout(8, 0));
        mh.add(prev, BorderLayout.WEST);
        mh.add(monthLabel, BorderLayout.CENTER);
        mh.add(next, BorderLayout.EAST);
        calCard.add(mh, BorderLayout.NORTH);
        calCard.add(grid, BorderLayout.CENTER);
        calCard.add(legend(), BorderLayout.SOUTH);

        JPanel center = Fx.panel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        gc.gridx = 0; gc.weightx = 0.42; gc.insets = new Insets(0, 0, 0, 16);
        center.add(calCard, gc);
        gc.gridx = 1; gc.weightx = 0.58; gc.insets = new Insets(0, 0, 0, 0);
        center.add(listHolder, gc);
        add(center, BorderLayout.CENTER);

        am.addListener(this::refresh);
        refresh();
    }

    private JComponent legend() {
        JPanel p = Fx.panel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        Object[][] items = {{"High", RED}, {"Medium", ORANGE}, {"Low", GREEN}};
        for (Object[] it : items) {
            Color c = (Color) it[1];
            JPanel one = Fx.panel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            one.add(new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(12, 16); }
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create(); Fx.aa(g); g.setColor(c); g.fillOval(1, 3, 10, 10); g.dispose();
                }
            });
            one.add(new ThemedLabel((String) it[0], 12, false, ThemedLabel.Kind.MUTED));
            p.add(one);
        }
        return p;
    }

    private void paintDots(Graphics2D g, LocalDate d, int w, int h) {
        List<Assignment> list = am.dueOn(d);
        if (list.isEmpty()) return;
        boolean overdue = false;
        for (Assignment a : list) if (a.isOverdue()) overdue = true;
        if (overdue) {
            g.setColor(Fx.alpha(RED, 30));
            g.fillRect(0, 0, w, h);
        }
        int n = Math.min(4, list.size());
        int total = n * 14;
        int x = (w - total) / 2 + 3, y = Math.max(MonthGrid.NUM_H + 4, h - 22);
        for (int i = 0; i < n; i++) {
            Assignment a = list.get(i);
            Color c = Fx.priorityColor(a.getPriority());
            if (a.isCompleted()) c = Fx.alpha(c, 90);
            g.setColor(c);
            g.fillOval(x + i * 14, y, 10, 10);
            if (a.isCompleted()) {
                g.setColor(ThemeManager.t().text);
                g.setStroke(new BasicStroke(1.2f));
                g.drawLine(x + i * 14 + 2, y + 5, x + i * 14 + 4, y + 7);
                g.drawLine(x + i * 14 + 4, y + 7, x + i * 14 + 8, y + 3);
            }
        }
        if (list.size() > 4) {
            g.setColor(ThemeManager.t().muted);
            g.setFont(Fx.font(10, Font.BOLD));
            g.drawString("+" + (list.size() - 4), x + 4 * 14, y + 9);
        }
    }

    @Override public void refresh() {
        YearMonth m = grid.getMonth();
        monthLabel.setText(m.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + m.getYear());
        grid.repaint();
        buildStats();
        buildList();
    }

    private void buildStats() {
        statsRow.removeAll();
        ResponsiveGrid g = new ResponsiveGrid(200, 14, 142);
        ProgressCard total = new ProgressCard("Total", Icons.Type.PLANNER);
        total.setValue(String.valueOf(am.total()));
        total.setSubtitle("all assignments");
        ProgressCard pending = new ProgressCard("Pending", Icons.Type.CLOCK).tint(ORANGE);
        pending.setValue(String.valueOf(am.pendingCount()));
        pending.setSubtitle("still to finish");
        pending.setProgress(am.total() == 0 ? 0 : am.pendingCount() * 100 / am.total());
        ProgressCard done = new ProgressCard("Completed", Icons.Type.CHECK).tint(GREEN);
        done.setValue(String.valueOf(am.completedCount()));
        done.setSubtitle("handed in");
        done.setProgress(am.total() == 0 ? 0 : am.completedCount() * 100 / am.total());
        ProgressCard over = new ProgressCard("Overdue", Icons.Type.FLAG).tint(RED);
        over.setValue(String.valueOf(am.overdueCount()));
        over.setSubtitle(am.overdueCount() > 0 ? "needs attention" : "all on track");
        over.setProgress(am.total() == 0 ? 0 : am.overdueCount() * 100 / am.total());
        g.add(total); g.add(pending); g.add(done); g.add(over);
        statsRow.add(g, BorderLayout.CENTER);
        statsRow.revalidate();
        statsRow.repaint();
    }

    private void buildList() {
        listHolder.removeAll();
        ResponsiveGrid list = new ResponsiveGrid(10000, 12, 0);
        List<Assignment> pending = am.pending();
        list.add(sectionHeader("Upcoming and pending", pending.size()));
        if (pending.isEmpty()) list.add(new ThemedLabel("No pending assignments. Click a date to add one.", 14, false, ThemedLabel.Kind.MUTED));
        for (Assignment a : pending) list.add(new AssignmentCard(a));
        List<Assignment> done = am.completed();
        list.add(sectionHeader("Completed", done.size()));
        if (done.isEmpty()) list.add(new ThemedLabel("Completed assignments will appear here.", 14, false, ThemedLabel.Kind.MUTED));
        for (Assignment a : done) list.add(new AssignmentCard(a));
        JScrollPane sp = Fx.vscroll(list);
        listHolder.add(sp, BorderLayout.CENTER);
        listHolder.revalidate();
        listHolder.repaint();
    }

    private JComponent sectionHeader(String text, int count) {
        JPanel p = Fx.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.add(new ThemedLabel(text, 18, true));
        p.add(new Badge(String.valueOf(count), ThemeManager.t().accent));
        return p;
    }

    /** One assignment: priority strip, countdown, progress bar and actions. */
    private class AssignmentCard extends RoundedPanel {
        private final Color strip;

        AssignmentCard(Assignment a) {
            super(Role.CARD, 20, true, new BorderLayout(12, 0));
            pad(14);
            setBorder(BorderFactory.createEmptyBorder(RoundedPanel.SHADOW + 14, RoundedPanel.SHADOW + 24, RoundedPanel.SHADOW + 16, RoundedPanel.SHADOW + 14));
            strip = a.isCompleted() ? Fx.alpha(Fx.priorityColor(a.getPriority()), 110) : Fx.priorityColor(a.getPriority());

            Color badgeColor = a.isCompleted() ? GREEN : a.isOverdue() ? RED : a.daysLeft() <= 3 ? ORANGE : GREEN;
            JPanel top = Fx.panel(new BorderLayout(10, 0));
            ThemedLabel name = new ThemedLabel(a.getName(), 17, true);
            name.setStrike(a.isCompleted());
            if (a.isCompleted()) name.setKind(ThemedLabel.Kind.MUTED);
            top.add(name, BorderLayout.CENTER);
            top.add(new Badge(a.countdownText(), badgeColor), BorderLayout.EAST);

            String meta = a.getSubject() + "  -  Due " + a.getDueDate().format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
                + "  -  " + a.getPriority().label() + " priority";
            JPanel mid = Fx.panel(new BorderLayout(0, 3));
            mid.add(new ThemedLabel(meta, 12, true, ThemedLabel.Kind.MUTED), BorderLayout.NORTH);
            if (!a.getDescription().isEmpty()) {
                String d = a.getDescription().replace('\n', ' ');
                mid.add(new ThemedLabel(d.length() > 90 ? d.substring(0, 90) + "..." : d, 12, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
            }

            ThemedProgressBar bar = new ThemedProgressBar();
            bar.setColor(a.isCompleted() ? GREEN : a.isOverdue() ? RED : ThemeManager.t().accent);
            bar.setValue(a.getProgress());
            ThemedLabel pct = new ThemedLabel(a.getProgress() + "%", 13, true, ThemedLabel.Kind.ACCENT);
            JPanel prog = Fx.panel(new BorderLayout(10, 0));
            prog.add(bar, BorderLayout.CENTER);
            prog.add(pct, BorderLayout.EAST);

            JPanel actions = Fx.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            RoundedButton toggle = new RoundedButton(a.isCompleted() ? "Reopen" : "Mark done",
                a.isCompleted() ? RoundedButton.Style.SECONDARY : RoundedButton.Style.PRIMARY).size(12, 14, 30);
            RoundedButton edit = new RoundedButton("Edit", RoundedButton.Style.SECONDARY).size(12, 14, 30);
            RoundedButton del = new RoundedButton("Delete", RoundedButton.Style.GHOST).size(12, 14, 30);
            toggle.addActionListener(e -> am.setCompleted(a, !a.isCompleted()));
            edit.addActionListener(e -> AssignmentDialog.open(AssignmentCalendarPanel.this, am, a, a.getDueDate()));
            del.addActionListener(e -> {
                if (ThemedDialog.confirm(AssignmentCalendarPanel.this, "Delete assignment", "Delete \"" + a.getName() + "\"?", "Delete")) am.delete(a);
            });
            actions.add(toggle); actions.add(edit); actions.add(del);

            JPanel body = Fx.panel(new BorderLayout(0, 8));
            JPanel upper = Fx.panel(new BorderLayout(0, 6));
            upper.add(top, BorderLayout.NORTH);
            upper.add(mid, BorderLayout.CENTER);
            body.add(upper, BorderLayout.NORTH);
            body.add(prog, BorderLayout.CENTER);
            body.add(actions, BorderLayout.SOUTH);
            add(body, BorderLayout.CENTER);
        }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            Fx.aa(g);
            int s = RoundedPanel.SHADOW;
            g.setColor(strip);
            g.fill(new RoundRectangle2D.Float(s + 10, s + 14, 6, getHeight() - 2 * s - 30, 6, 6));
            g.dispose();
        }
    }
}
