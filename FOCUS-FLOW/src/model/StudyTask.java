package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class StudyTask implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id = UUID.randomUUID().toString();
    private LocalDate date;
    private String subject;
    private String title;
    private String notes;
    private String startTime;   // "" or HH:mm
    private boolean completed;

    public StudyTask(LocalDate date, String subject, String title, String notes, String startTime, boolean completed) {
        this.date = date; this.subject = subject; this.title = title;
        this.notes = notes; this.startTime = startTime; this.completed = completed;
    }

    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getSubject() { return subject == null ? "" : subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getTitle() { return title == null ? "" : title; }
    public void setTitle(String title) { this.title = title; }
    public String getNotes() { return notes == null ? "" : notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getStartTime() { return startTime == null ? "" : startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
