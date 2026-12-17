package ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.*;
import manager.*;
import manager.FocusManager;
import manager.ThemeManager.Role;
import model.Assignment;
import model.StudyTask;
import ui.components.*;

public class DashboardPanel extends RoundedPanel implements Refreshable {
    private static final int FOCUS_GOAL_MINUTES = 60;
    private final ThemeManager tm;
    private final StudyManager sm;
    private final AssignmentManager am;
    private final FocusManager fm;
    private final IntConsumer nav;

    public DashboardPanel(ThemeManager tm, StudyManager sm, AssignmentManager am, FocusManager fm, IntConsumer nav) {
        super(Role.BG, 0, false);
        this.tm = tm; this.sm = sm; this.am = am; this.fm = fm; this.nav = nav;
        refresh();
    }

    @Override public void refresh() {
        removeAll();
        JPanel content = Fx.panel(new BorderLayout(0, 20));
        content.setBorder(BorderFactory.createEmptyBorder(26, 28, 28, 28));
        content.add(header(), BorderLayout.NORTH);
        JPanel body = Fx.panel(new BorderLayout(0, 12));
        body.add(stats(), BorderLayout.NORTH);
        body.add(cards(), BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);
        add(Fx.vscroll(content), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JComponent header() {
        int hr = LocalTime.now().getHour();
        String greet = hr < 12 ? "Good morning" : hr < 18 ? "Good afternoon" : "Good evening";
        JPanel left = Fx.panel(new BorderLayout(0, 4));
        left.add(new ThemedLabel(greet + ", " + tm.getDisplayName(), 30, true), BorderLayout.NORTH);
        left.add(new ThemedLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")) + "  -  welcome to Focus Flow",
                 14, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
        JPanel right = Fx.panel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        RoundedButton f = new RoundedButton("Start focus", RoundedButton.Style.PRIMARY).icon(Icons.Type.LEAF);
        RoundedButton t = new RoundedButton("Add task", RoundedButton.Style.SECONDARY).icon(Icons.Type.PLUS);
        RoundedButton a = new RoundedButton("Add assignment", RoundedButton.Style.SECONDARY).icon(Icons.Type.PLUS);
        f.addActionListener(e -> nav.accept(1));
        t.addActionListener(e -> TaskDialog.open(this, sm, null, LocalDate.now()));
        a.addActionListener(e -> AssignmentDialog.open(this, am, null, LocalDate.now()));
        right.add(f); right.add(t); right.add(a);
        JPanel h = Fx.panel(new BorderLayout(20, 0));
        h.add(left, BorderLayout.CENTER);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JComponent stats() {
        ResponsiveGrid g = new ResponsiveGrid(230, 16, 140);
        ProgressCard sessions = new ProgressCard("Focus sessions", Icons.Type.CLOCK);
        sessions.setValue(String.valueOf(fm.totalSessions()));
        sessions.setSubtitle("completed sessions");
        long total = fm.totalFocusSeconds();
        ProgressCard hours = new ProgressCard("Focus hours", Icons.Type.CLOCK);
        hours.setValue(String.format("%.1f h", total / 3600.0));
        hours.setSubtitle("Today: " + Fx.duration(fm.todayFocusSeconds()));
        ProgressCard plants = new ProgressCard("Plants grown", Icons.Type.LEAF);
        plants.setValue(String.valueOf(fm.getPlants().size()));
        plants.setSubtitle("in your garden");
        ProgressCard pending = new ProgressCard("Pending assignments", Icons.Type.FLAG);
        pending.setValue(String.valueOf(am.pendingCount()));
        int overdue = am.overdueCount();
        pending.setSubtitle(overdue > 0 ? overdue + " overdue" : am.completedCount() + " completed");
        if (overdue > 0) pending.tint(new Color(226, 84, 76));
        pending.setProgress(am.total() == 0 ? 0 : am.completedCount() * 100 / am.total());
        g.add(sessions); g.add(hours); g.add(plants); g.add(pending);
        return g;
    }

    private JComponent cards() {
        ResponsiveGrid g = new ResponsiveGrid(340, 16, 0);
        g.add(todayCard());
        g.add(upcomingCard());
        g.add(progressCard());
        g.add(quickCard());
        return g;
    }

    private RoundedPanel card(String title, String right) {
        RoundedPanel c = new RoundedPanel(Role.CARD, 22, true, new BorderLayout(0, 12));
        c.pad(18);
        JPanel head = Fx.panel(new BorderLayout());
        head.add(new ThemedLabel(title, 17, true), BorderLayout.WEST);
        if (right != null) head.add(new ThemedLabel(right, 13, true, ThemedLabel.Kind.ACCENT), BorderLayout.EAST);
        c.add(head, BorderLayout.NORTH);
        return c;
    }

    private JComponent todayCard() {
        List<StudyTask> tasks = sm.today();
        RoundedPanel c = card("Today's study tasks", tasks.isEmpty() ? null : sm.completedCount(LocalDate.now()) + "/" + tasks.size() + " done");
        JPanel list = Fx.panel(new GridLayout(0, 1, 0, 6));
        if (tasks.isEmpty()) {
            list.add(new ThemedLabel("Nothing planned for today yet.", 14, false, ThemedLabel.Kind.MUTED));
        }
        int shown = 0;
        for (StudyTask t : tasks) {
            if (shown++ >= 6) { list.add(new ThemedLabel("+ " + (tasks.size() - 6) + " more in the planner", 13, false, ThemedLabel.Kind.MUTED)); break; }
            JPanel row = Fx.panel(new BorderLayout(8, 0));
            row.add(new ThemedCheck(t.isCompleted(), () -> sm.setCompleted(t, !t.isCompleted())), BorderLayout.WEST);
            JPanel txt = Fx.panel(new BorderLayout());
            ThemedLabel title = new ThemedLabel(t.getTitle(), 14, true);
            title.setStrike(t.isCompleted());
            if (t.isCompleted()) title.setKind(ThemedLabel.Kind.MUTED);
            String sub = t.getSubject() + (t.getStartTime().isEmpty() ? "" : "  -  " + t.getStartTime());
            txt.add(title, BorderLayout.NORTH);
            txt.add(new ThemedLabel(sub, 12, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
            row.add(txt, BorderLayout.CENTER);
            JComponent dot = new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(12, 12); }
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g2 = (Graphics2D) g0.create(); Fx.aa(g2);
                    g2.setColor(Fx.subjectColor(t.getSubject())); g2.fillOval(1, getHeight() / 2 - 5, 10, 10); g2.dispose();
                }
            };
            row.add(dot, BorderLayout.EAST);
            list.add(row);
        }
        JPanel wrap = Fx.panel(new BorderLayout());
        wrap.add(list, BorderLayout.NORTH);
        c.add(wrap, BorderLayout.CENTER);
        RoundedButton add = new RoundedButton("Add task", RoundedButton.Style.SECONDARY).icon(Icons.Type.PLUS).size(13, 16, 34);
        add.addActionListener(e -> TaskDialog.open(this, sm, null, LocalDate.now()));
        JPanel south = Fx.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        south.add(add);
        c.add(south, BorderLayout.SOUTH);
        return c;
    }

    private JComponent upcomingCard() {
        List<Assignment> up = am.upcoming(5);
        RoundedPanel c = card("Upcoming assignments", am.pendingCount() + " pending");
        JPanel list = Fx.panel(new GridLayout(0, 1, 0, 8));
        if (up.isEmpty()) list.add(new ThemedLabel("No pending assignments. Nice work!", 14, false, ThemedLabel.Kind.MUTED));
        for (Assignment a : up) {
            JPanel row = Fx.panel(new BorderLayout(10, 0));
            Color pc = Fx.priorityColor(a.getPriority());
            JComponent bar = new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(6, 36); }
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g2 = (Graphics2D) g0.create(); Fx.aa(g2);
                    g2.setColor(pc); g2.fillRoundRect(0, 0, 6, getHeight(), 6, 6); g2.dispose();
                }
            };
            JPanel txt = Fx.panel(new BorderLayout());
            txt.add(new ThemedLabel(a.getName(), 14, true), BorderLayout.NORTH);
            txt.add(new ThemedLabel(a.getSubject() + "  -  " + a.getPriority().label() + " priority", 12, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
            Color bc = a.isOverdue() ? new Color(226, 84, 76) : a.daysLeft() <= 3 ? new Color(240, 160, 48) : new Color(76, 175, 106);
            row.add(bar, BorderLayout.WEST);
            row.add(txt, BorderLayout.CENTER);
            row.add(new Badge(a.countdownText(), bc), BorderLayout.EAST);
            list.add(row);
        }
        JPanel wrap = Fx.panel(new BorderLayout());
        wrap.add(list, BorderLayout.NORTH);
        c.add(wrap, BorderLayout.CENTER);
        return c;
    }

    private JComponent progressCard() {
        List<StudyTask> tasks = sm.today();
        int done = sm.completedCount(LocalDate.now());
        int taskPct = tasks.isEmpty() ? 0 : done * 100 / tasks.size();
        long mins = fm.todayFocusSeconds() / 60;
        int focusPct = (int) Math.min(100, mins * 100 / FOCUS_GOAL_MINUTES);
        int overall = tasks.isEmpty() ? focusPct : (taskPct + focusPct) / 2;
        RoundedPanel c = card("Daily productivity", null);
        JPanel body = Fx.panel(new GridLayout(0, 1, 0, 8));
        body.add(new ThemedLabel(overall + "%", 40, true, ThemedLabel.Kind.ACCENT));
        ThemedProgressBar all = new ThemedProgressBar();
        all.setValue(overall);
        body.add(all);
        body.add(new ThemedLabel("Study tasks: " + done + " of " + tasks.size() + " done", 13, false, ThemedLabel.Kind.MUTED));
        ThemedProgressBar tb = new ThemedProgressBar();
        tb.setValue(taskPct);
        body.add(tb);
        body.add(new ThemedLabel("Focus: " + mins + " of " + FOCUS_GOAL_MINUTES + " min daily goal", 13, false, ThemedLabel.Kind.MUTED));
        ThemedProgressBar fb = new ThemedProgressBar();
        fb.setValue(focusPct);
        body.add(fb);
        JPanel wrap = Fx.panel(new BorderLayout());
        wrap.add(body, BorderLayout.NORTH);
        c.add(wrap, BorderLayout.CENTER);
        return c;
    }

    private JComponent quickCard() {
        RoundedPanel c = card("Quick navigation", null);
        JPanel grid = Fx.panel(new GridLayout(0, 2, 10, 10));
        String[] names = {"Focus Garden", "Study Planner", "Assignments", "Settings"};
        Icons.Type[] icons = {Icons.Type.GARDEN, Icons.Type.PLANNER, Icons.Type.CALENDAR, Icons.Type.SETTINGS};
        for (int i = 0; i < 4; i++) {
            final int target = i + 1;
            RoundedButton b = new RoundedButton(names[i], i == 0 ? RoundedButton.Style.PRIMARY : RoundedButton.Style.SECONDARY)
                .icon(icons[i]).size(13, 10, 46);
            b.addActionListener(e -> nav.accept(target));
            grid.add(b);
        }
        JPanel wrap = Fx.panel(new BorderLayout());
        wrap.add(grid, BorderLayout.NORTH);
        c.add(wrap, BorderLayout.CENTER);
        return c;
    }
}
