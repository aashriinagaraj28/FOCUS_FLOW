package ui;

import java.awt.*;
import javax.swing.*;
import manager.*;
import manager.FocusManager;
import manager.ThemeManager.Role;
import ui.components.Icons;
import ui.components.RoundedPanel;

/** The whole window content: permanent sidebar plus a CardLayout of screens. */
public class AppShell extends RoundedPanel {
    public static final String[] NAMES = {"Dashboard", "Focus Garden", "Study Planner", "Assignment Calendar", "Settings"};
    private static final Icons.Type[] ICONS = {Icons.Type.DASHBOARD, Icons.Type.GARDEN, Icons.Type.PLANNER, Icons.Type.CALENDAR, Icons.Type.SETTINGS};

    public final StorageManager storage;
    public final ThemeManager themes;
    public final StudyManager study;
    public final AssignmentManager assignments;
    public final FocusManager focus;
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = new JPanel(cards);
    private final Refreshable[] screens;
    private final Sidebar sidebar;

    public AppShell(StorageManager storage) {
        super(Role.BG, 0, false, new BorderLayout());
        this.storage = storage;
        themes = new ThemeManager(storage);
        study = new StudyManager(storage);
        assignments = new AssignmentManager(storage);
        focus = new FocusManager(storage);

        DashboardPanel dash = new DashboardPanel(themes, study, assignments, focus, this::showScreen);
        FocusGardenPanel garden = new FocusGardenPanel(focus);
        StudyCalendarPanel planner = new StudyCalendarPanel(study);
        AssignmentCalendarPanel assign = new AssignmentCalendarPanel(assignments);
        SettingsPanel settings = new SettingsPanel(themes, storage.getFile());
        screens = new Refreshable[]{dash, garden, planner, assign, settings};

        stack.setOpaque(false);
        for (int i = 0; i < NAMES.length; i++) stack.add((Component) screens[i], NAMES[i]);

        sidebar = new Sidebar(NAMES, ICONS, this::showScreen, themes);
        add(sidebar, BorderLayout.WEST);
        add(stack, BorderLayout.CENTER);

        // Any data change re-syncs the dashboard; theme / name changes refresh everything.
        Runnable dataChanged = dash::refresh;
        study.addListener(dataChanged);
        assignments.addListener(dataChanged);
        focus.addListener(dataChanged);
        themes.addListener(() -> {
            for (Refreshable r : screens) r.refresh();
            repaint();
        });
        showScreen(0);
    }

    public void showScreen(int index) {
        screens[index].refresh();
        cards.show(stack, NAMES[index]);
        sidebar.setSelected(index);
    }
}
