package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.*;
import manager.FocusManager;
import manager.FocusManager.State;
import manager.ThemeManager;
import manager.ThemeManager.Role;
import manager.ThemeManager.Theme;
import model.GrowthStage;
import model.Plant;
import model.PlantType;
import ui.components.*;

public class FocusGardenPanel extends RoundedPanel implements Refreshable {
    private final FocusManager fm;
    private final CircularTimer circle = new CircularTimer();
    private final RoundedButton startBtn = new RoundedButton("Start", RoundedButton.Style.PRIMARY).size(14, 18, 42);
    private final RoundedButton pauseBtn = new RoundedButton("Pause", RoundedButton.Style.SECONDARY).size(14, 18, 42);
    private final RoundedButton resetBtn = new RoundedButton("Reset", RoundedButton.Style.SECONDARY).size(14, 18, 42);
    private final RoundedButton finishBtn = new RoundedButton("Finish", RoundedButton.Style.SECONDARY).size(14, 18, 42);
    private final RoundedButton tabFocus = new RoundedButton("Focus Timer", RoundedButton.Style.SECONDARY).size(14, 22, 40);
    private final RoundedButton tabGarden = new RoundedButton("My Garden", RoundedButton.Style.SECONDARY).size(14, 22, 40);
    private final Stepper hours = new Stepper("HOURS", 0, 0, 12);
    private final Stepper minutes = new Stepper("MINUTES", 25, 0, 59);
    private final ThemedLabel hint = new ThemedLabel(" ", 13, false, ThemedLabel.Kind.MUTED);
    private final ThemedLabel durationInfo = new ThemedLabel(" ", 13, true, ThemedLabel.Kind.ACCENT);
    private final PlantChoice[] choices = new PlantChoice[PlantType.values().length];
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = Fx.panel(cards);
    private final JPanel gardenBody = Fx.panel(new BorderLayout(0, 16));
    private final JPanel presets = Fx.panel(new FlowLayout(FlowLayout.LEFT, 6, 6));
    private boolean adjusting;
    private double phase;

    public FocusGardenPanel(FocusManager fm) {
        super(Role.BG, 0, false, new BorderLayout(0, 16));
        this.fm = fm;
        setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));

        JPanel head = Fx.panel(new BorderLayout(20, 0));
        JPanel titles = Fx.panel(new BorderLayout(0, 4));
        titles.add(new ThemedLabel("Focus Garden", 30, true), BorderLayout.NORTH);
        titles.add(new ThemedLabel("Stay focused and watch your plant grow. Finish the session to add it to your garden.", 14, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
        JPanel tabs = Fx.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tabs.add(tabFocus); tabs.add(tabGarden);
        head.add(titles, BorderLayout.CENTER);
        head.add(tabs, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        stack.add(buildFocusView(), "focus");
        stack.add(gardenBody, "garden");
        add(stack, BorderLayout.CENTER);

        tabFocus.addActionListener(e -> showTab(true));
        tabGarden.addActionListener(e -> showTab(false));
        showTab(true);

        startBtn.addActionListener(e -> fm.start());
        pauseBtn.addActionListener(e -> { if (fm.getState() == State.RUNNING) fm.pause(); else if (fm.getState() == State.PAUSED) fm.resume(); });
        resetBtn.addActionListener(e -> fm.reset());
        finishBtn.addActionListener(e -> onFinish());

        hours.setOnChange(this::onDurationChanged);
        minutes.setOnChange(this::onDurationChanged);

        fm.addTickListener(this::updateView);
        fm.addListener(this::updateControls);
        fm.setCompletionListener(p -> SwingUtilities.invokeLater(() -> {
            rebuildGarden();
            ThemedDialog.message(this, "Plant grown!", "Great focus! Your " + p.getType().label() + " finished growing after "
                + Fx.duration(p.getSessionSeconds()) + " and has been added to your garden. You now have "
                + fm.getPlants().size() + " plant" + (fm.getPlants().size() == 1 ? "" : "s") + ".");
        }));

        new javax.swing.Timer(40, e -> {
            phase += 0.05;
            circle.setSway(Math.sin(phase) * 1.8);
            if (isShowing() && stack.isVisible()) circle.repaint();
        }).start();

        syncSteppers();
        refresh();
    }

    private void showTab(boolean focus) {
        cards.show(stack, focus ? "focus" : "garden");
        tabFocus.setToggled(focus);
        tabGarden.setToggled(!focus);
        if (!focus) rebuildGarden();
    }

    // ---- focus view -------------------------------------------------------------------
    private JComponent buildFocusView() {
        JPanel view = Fx.panel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1; gc.gridy = 0;

        RoundedPanel timerCard = new RoundedPanel(Role.CARD, 28, true, new BorderLayout(0, 8));
        timerCard.pad(16);
        timerCard.add(circle, BorderLayout.CENTER);
        JPanel south = Fx.panel(new BorderLayout(0, 12));
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        south.add(hint, BorderLayout.NORTH);
        JPanel controls = Fx.panel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        controls.add(startBtn); controls.add(pauseBtn); controls.add(resetBtn); controls.add(finishBtn);
        south.add(controls, BorderLayout.CENTER);
        timerCard.add(south, BorderLayout.SOUTH);
        gc.gridx = 0; gc.weightx = 1; gc.insets = new Insets(0, 0, 0, 16);
        view.add(timerCard, gc);

        JPanel right = Fx.panel(new BorderLayout(0, 16));
        right.setPreferredSize(new Dimension(390, 0));
        right.add(plantPickerCard(), BorderLayout.NORTH);
        JPanel rest = Fx.panel(new BorderLayout());
        rest.add(durationCard(), BorderLayout.NORTH);
        right.add(rest, BorderLayout.CENTER);
        gc.gridx = 1; gc.weightx = 0; gc.insets = new Insets(0, 0, 0, 0);
        view.add(right, gc);
        return view;
    }

    private JComponent plantPickerCard() {
        RoundedPanel c = new RoundedPanel(Role.CARD, 24, true, new BorderLayout(0, 12));
        c.pad(16);
        c.add(new ThemedLabel("Choose your plant", 17, true), BorderLayout.NORTH);
        ResponsiveGrid grid = new ResponsiveGrid(80, 8, 120);
        PlantType[] types = PlantType.values();
        for (int i = 0; i < types.length; i++) {
            choices[i] = new PlantChoice(types[i]);
            grid.add(choices[i]);
        }
        c.add(grid, BorderLayout.CENTER);
        return c;
    }

    private JComponent durationCard() {
        RoundedPanel c = new RoundedPanel(Role.CARD, 24, true, new BorderLayout(0, 12));
        c.pad(16);
        JPanel head = Fx.panel(new BorderLayout());
        head.add(new ThemedLabel("Session length", 17, true), BorderLayout.WEST);
        head.add(durationInfo, BorderLayout.EAST);
        c.add(head, BorderLayout.NORTH);
        JPanel steppers = Fx.panel(new GridLayout(1, 2, 18, 0));
        steppers.add(hours); steppers.add(minutes);
        JPanel body = Fx.panel(new BorderLayout(0, 10));
        body.add(steppers, BorderLayout.NORTH);
        int[][] pre = {{0, 10}, {0, 15}, {0, 25}, {0, 45}, {1, 0}};
        for (int[] p : pre) {
            String label = p[0] > 0 ? p[0] + " h" : p[1] + " min";
            RoundedButton b = new RoundedButton(label, RoundedButton.Style.SECONDARY).size(12, 12, 28);
            b.addActionListener(e -> {
                if (fm.isActive()) return;
                adjusting = true;
                hours.setValue(p[0], false);
                minutes.setValue(p[1], false);
                adjusting = false;
                onDurationChanged();
            });
            presets.add(b);
        }
        body.add(presets, BorderLayout.CENTER);
        body.add(new ThemedLabel("Choose anything from 1 minute to 12 hours.", 12, false, ThemedLabel.Kind.MUTED), BorderLayout.SOUTH);
        c.add(body, BorderLayout.CENTER);
        return c;
    }

    private void onDurationChanged() {
        if (adjusting) return;
        adjusting = true;
        int h = hours.getValue(), m = minutes.getValue();
        if (h >= 12) { m = 0; minutes.setValue(0, false); }
        if (h == 0 && m == 0) { m = 1; minutes.setValue(1, false); }
        adjusting = false;
        fm.setDuration((h * 60 + m) * 60);
    }

    private void syncSteppers() {
        adjusting = true;
        int total = fm.getTotalSeconds() / 60;
        hours.setValue(total / 60, false);
        minutes.setValue(total % 60, false);
        adjusting = false;
    }

    private void onFinish() {
        if (!fm.isActive()) return;
        if (ThemedDialog.confirm(this, "End session early?",
                "Your plant is only " + (int) (fm.progress() * 100) + "% grown. If you finish now it will not be added to your garden.", "End session")) {
            fm.reset();
        }
    }

    private static String fmt(int secs) {
        int h = secs / 3600, m = (secs % 3600) / 60, s = secs % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }

    private void updateView() {
        State st = fm.getState();
        int remaining = st == State.IDLE ? fm.getTotalSeconds() : fm.getRemainingSeconds();
        int stage = fm.stage();
        circle.setData(fm.progress(), fmt(remaining), fm.getPlant(), stage,
            "Stage " + (stage + 1) + " of 6  -  " + GrowthStage.name(stage));
        String msg;
        switch (st) {
            case RUNNING: msg = (int) (fm.progress() * 100) + "% grown  -  stay focused!"; break;
            case PAUSED: msg = "Paused  -  press Resume to keep growing"; break;
            case COMPLETED: msg = "Completed! Your " + fm.getPlant().label() + " is fully grown."; break;
            default: msg = "Ready to plant a " + fm.getPlant().label() + "  -  press Start"; break;
        }
        hint.setText(msg);
    }

    private void updateControls() {
        State st = fm.getState();
        boolean active = fm.isActive();
        startBtn.setEnabled(!active);
        pauseBtn.setEnabled(active);
        pauseBtn.setText(st == State.PAUSED ? "Resume" : "Pause");
        resetBtn.setEnabled(st != State.IDLE);
        finishBtn.setEnabled(active);
        hours.setEnabled(!active);
        minutes.setEnabled(!active);
        for (Component c : presets.getComponents()) c.setEnabled(!active);
        for (PlantChoice pc : choices) { pc.setEnabled(!active); pc.repaint(); }
        durationInfo.setText(Fx.duration(fm.getTotalSeconds()));
        if (!fm.isActive() && st != State.COMPLETED) syncSteppers();
        updateView();
    }

    @Override public void refresh() {
        updateControls();
        rebuildGarden();
    }

    // ---- garden gallery ---------------------------------------------------------------
    private void rebuildGarden() {
        gardenBody.removeAll();
        List<Plant> plants = new ArrayList<>(fm.getPlants());
        Collections.reverse(plants);

        RoundedPanel header = new RoundedPanel(Role.CARD, 22, true, new BorderLayout(12, 0));
        header.pad(16);
        JPanel t = Fx.panel(new BorderLayout(0, 2));
        t.add(new ThemedLabel("Your garden", 20, true), BorderLayout.NORTH);
        t.add(new ThemedLabel("Every plant here was grown by a completed focus session.", 13, false, ThemedLabel.Kind.MUTED), BorderLayout.CENTER);
        JPanel stats = Fx.panel(new FlowLayout(FlowLayout.RIGHT, 24, 0));
        stats.add(stat(String.valueOf(plants.size()), "plants grown"));
        stats.add(stat(String.valueOf(fm.totalSessions()), "sessions"));
        stats.add(stat(Fx.duration(fm.totalFocusSeconds()), "total focus"));
        header.add(t, BorderLayout.CENTER);
        header.add(stats, BorderLayout.EAST);
        gardenBody.add(header, BorderLayout.NORTH);

        if (plants.isEmpty()) {
            JComponent empty = new JComponent() {
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Fx.aa(g);
                    Theme th = ThemeManager.t();
                    int w = getWidth(), h = getHeight();
                    g.setPaint(new GradientPaint(0, 0, th.gardenTop, 0, h, th.gardenBottom));
                    g.fill(new RoundRectangle2D.Float(8, 8, w - 16, h - 16, 40, 40));
                    PlantRenderer.paint(g, PlantType.SUNFLOWER, 0, w / 2.0 - 70, h / 2.0 - 140, 140, 168, 0);
                    g.setColor(th.text);
                    g.setFont(Fx.font(20, Font.BOLD));
                    String a = "Your garden is waiting for its first plant";
                    g.drawString(a, (w - g.getFontMetrics().stringWidth(a)) / 2, h / 2 + 62);
                    g.setColor(th.muted);
                    g.setFont(Fx.font(14, Font.PLAIN));
                    String b = "Complete a focus session and it will bloom here.";
                    g.drawString(b, (w - g.getFontMetrics().stringWidth(b)) / 2, h / 2 + 90);
                    g.dispose();
                }
            };
            gardenBody.add(empty, BorderLayout.CENTER);
        } else {
            ResponsiveGrid grid = new ResponsiveGrid(200, 16, 290);
            for (Plant p : plants) grid.add(new GardenCard(p));
            gardenBody.add(Fx.vscroll(grid), BorderLayout.CENTER);
        }
        gardenBody.revalidate();
        gardenBody.repaint();
    }

    private JComponent stat(String value, String label) {
        JPanel p = Fx.panel(new BorderLayout());
        ThemedLabel v = new ThemedLabel(value, 22, true, ThemedLabel.Kind.ACCENT);
        v.setHorizontalAlignment(SwingConstants.CENTER);
        ThemedLabel l = new ThemedLabel(label, 12, false, ThemedLabel.Kind.MUTED);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(v, BorderLayout.NORTH);
        p.add(l, BorderLayout.CENTER);
        return p;
    }

    // ---- inner components ---------------------------------------------------------------
    private class PlantChoice extends JComponent {
        private final PlantType type;
        private boolean hover;

        PlantChoice(PlantType type) {
            this.type = type;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { if (isEnabled() && contains(e.getPoint())) fm.setPlant(type); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Fx.aa(g);
            Theme t = ThemeManager.t();
            boolean sel = fm.getPlant() == type;
            int w = getWidth(), h = getHeight();
            g.setColor(sel ? Fx.blend(t.soft, t.accent, 0.18f) : hover && isEnabled() ? Fx.blend(t.soft, t.card, .4f) : t.soft);
            g.fill(new RoundRectangle2D.Float(0, 0, w, h, 20, 20));
            if (sel) {
                g.setColor(t.accent);
                g.setStroke(new BasicStroke(2.5f));
                g.draw(new RoundRectangle2D.Float(1.2f, 1.2f, w - 2.4f, h - 2.4f, 20, 20));
            }
            PlantRenderer.paint(g, type, 5, 4, 6, w - 8, h - 34, 0);
            g.setColor(isEnabled() || sel ? t.text : t.muted);
            g.setFont(Fx.font(11, Font.BOLD));
            String n = Fx.clip(g.getFontMetrics(), type.label(), w - 6);
            g.drawString(n, (w - g.getFontMetrics().stringWidth(n)) / 2, h - 10);
            g.dispose();
        }
    }

    private static class GardenCard extends JComponent {
        private final Plant plant;
        private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("MMM d, yyyy");

        GardenCard(Plant p) { plant = p; setOpaque(false); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Fx.aa(g);
            Theme t = ThemeManager.t();
            int s = 8, w = getWidth() - 2 * s, h = getHeight() - 2 * s;
            Fx.shadow(g, s, s, w, h, 22, s);
            g.translate(s, s);
            RoundRectangle2D card = new RoundRectangle2D.Float(0, 0, w, h, 44, 44);
            g.setColor(t.card);
            g.fill(card);
            Shape oldClip = g.getClip();
            g.clip(card);
            int sceneH = h - 92;
            g.setPaint(new GradientPaint(0, 0, t.gardenTop, 0, sceneH, t.gardenBottom));
            g.fillRect(0, 0, w, sceneH);
            g.setColor(Fx.alpha(t.accent, 40));
            g.fill(new Ellipse2D.Float(-20, sceneH - 26, w + 40, 60));
            PlantRenderer.paint(g, plant.getType(), plant.getStage(), 10, 8, w - 20, sceneH - 12, 0);
            g.setClip(oldClip);
            g.setColor(t.text);
            g.setFont(Fx.font(17, Font.BOLD));
            g.drawString(plant.getType().label(), 16, sceneH + 28);
            g.setColor(t.accent);
            g.setFont(Fx.font(12, Font.BOLD));
            g.drawString(GrowthStage.name(plant.getStage()), 16, sceneH + 47);
            g.setColor(t.muted);
            g.setFont(Fx.font(12, Font.PLAIN));
            g.drawString(Fx.clip(g.getFontMetrics(), "Session: " + Fx.duration(plant.getSessionSeconds()) + "  -  " + plant.getGrownAt().format(DF), w - 28), 16, sceneH + 66);
            g.dispose();
        }
    }
}
