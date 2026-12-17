package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Root object written to focusflow-data.ser. */
public class AppData implements Serializable {
    private static final long serialVersionUID = 1L;
    private UserSettings settings = new UserSettings();
    private List<StudyTask> tasks = new ArrayList<>();
    private List<Assignment> assignments = new ArrayList<>();
    private List<FocusSession> sessions = new ArrayList<>();
    private List<Plant> plants = new ArrayList<>();

    public UserSettings getSettings() { return settings; }
    public List<StudyTask> getTasks() { return tasks; }
    public List<Assignment> getAssignments() { return assignments; }
    public List<FocusSession> getSessions() { return sessions; }
    public List<Plant> getPlants() { return plants; }

    /** Replaces any null collection (e.g. from an older file) with an empty one. */
    public void repair() {
        if (settings == null) settings = new UserSettings();
        if (tasks == null) tasks = new ArrayList<>();
        if (assignments == null) assignments = new ArrayList<>();
        if (sessions == null) sessions = new ArrayList<>();
        if (plants == null) plants = new ArrayList<>();
    }
}
