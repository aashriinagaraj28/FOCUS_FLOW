package manager;

import java.awt.Color;
import java.util.List;
import model.UserSettings;

/** Holds the six themes and the currently active one (read live by every custom component). */
public class ThemeManager extends BaseManager {
    public enum Role { BG, SIDEBAR, CARD, SOFT, INPUT, ACCENT }

    public static final class Theme {
        public final String name;
        public final boolean dark;
        public final Color bg, sidebar, card, soft, input, border, text, muted, accent, onAccent, gardenTop, gardenBottom;

        Theme(String name, boolean dark, String bg, String sidebar, String card, String soft, String input,
              String border, String text, String muted, String accent, String onAccent, String gTop, String gBottom) {
            this.name = name; this.dark = dark;
            this.bg = Color.decode(bg); this.sidebar = Color.decode(sidebar); this.card = Color.decode(card);
            this.soft = Color.decode(soft); this.input = Color.decode(input); this.border = Color.decode(border);
            this.text = Color.decode(text); this.muted = Color.decode(muted); this.accent = Color.decode(accent);
            this.onAccent = Color.decode(onAccent); this.gardenTop = Color.decode(gTop); this.gardenBottom = Color.decode(gBottom);
        }

        public Color role(Role r) {
            switch (r) {
                case SIDEBAR: return sidebar;
                case CARD: return card;
                case SOFT: return soft;
                case INPUT: return input;
                case ACCENT: return accent;
                default: return bg;
            }
        }
    }

    public static final List<Theme> THEMES = List.of(
        new Theme("Sage Garden", false, "#EEF1E6", "#DDE5D0", "#FBFAF3", "#E6ECD9", "#FFFFFF", "#CBD5BA",
                  "#2F3E2C", "#6B7B65", "#6B8F5E", "#FFFFFF", "#F4F1DD", "#D5E2C3"),
        new Theme("Lavender Dream", false, "#F4F0FA", "#E6DDF5", "#FFFFFF", "#EEE8F8", "#FBF9FF", "#D8CCEB",
                  "#3B3054", "#7F739C", "#8E74C9", "#FFFFFF", "#FBF8FF", "#DCD0F0"),
        new Theme("Blush Pink", false, "#FCF1EE", "#F8DDDD", "#FFFAF6", "#FBE6E4", "#FFFFFF", "#F0CFCC",
                  "#5A3A3F", "#9C777B", "#D9798F", "#FFFFFF", "#FFF6EC", "#F6D3D0"),
        new Theme("Sky Blue", false, "#EDF5FC", "#D6E8F7", "#FFFFFF", "#E3F0FB", "#FFFFFF", "#C5DCEF",
                  "#1F3A56", "#5F809F", "#4A90D9", "#FFFFFF", "#F3F9FF", "#C9E0F3"),
        new Theme("Dark Forest", true, "#121C17", "#0D1511", "#1B2A22", "#243830", "#16241D", "#2F4A3C",
                  "#E3EFE4", "#93AD9B", "#5FB37A", "#0D1511", "#1D3026", "#0F1A14"),
        new Theme("Warm Mocha", false, "#F3EADF", "#E4D3BF", "#FBF5EC", "#EEDFCB", "#FFFDF9", "#D9C5AB",
                  "#4A3426", "#8A705C", "#9A6B47", "#FFFFFF", "#FAF1E3", "#E2CDB0")
    );

    private static Theme current = THEMES.get(0);

    /** The active theme. */
    public static Theme t() { return current; }

    private final StorageManager storage;

    public ThemeManager(StorageManager storage) {
        this.storage = storage;
        String saved = storage.data().getSettings().getThemeName();
        for (Theme th : THEMES) if (th.name.equals(saved)) current = th;
    }

    public void setTheme(Theme th) {
        current = th;
        storage.data().getSettings().setThemeName(th.name);
        storage.save();
        fireChanged();
    }

    public void setDisplayName(String name) {
        UserSettings s = storage.data().getSettings();
        s.setDisplayName(name == null ? "" : name.trim());
        storage.save();
        fireChanged();
    }

    public String getDisplayName() { return storage.data().getSettings().getDisplayName(); }
    public java.io.File dataFile() { return storage.getFile(); }
}
