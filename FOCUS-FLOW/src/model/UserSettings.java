package model;

import java.io.Serializable;

public class UserSettings implements Serializable {
    private static final long serialVersionUID = 1L;
    private String displayName = "Student";
    private String themeName = "Sage Garden";

    public String getDisplayName() { return displayName == null || displayName.isBlank() ? "Student" : displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getThemeName() { return themeName == null ? "Sage Garden" : themeName; }
    public void setThemeName(String themeName) { this.themeName = themeName; }
}
