package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class Assignment implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Priority {
        HIGH("High"), MEDIUM("Medium"), LOW("Low");
        private final String label;
        Priority(String label) { this.label = label; }
        public String label() { return label; }
    }

    private final String id = UUID.randomUUID().toString();
    private String name;
    private String subject;
    private String description;
    private LocalDate dueDate;
    private Priority priority;
    private int progress;
    private boolean completed;

    public Assignment(String name, String subject, String description, LocalDate dueDate,
                      Priority priority, int progress, boolean completed) {
        this.name = name; this.subject = subject; this.description = description;
        this.dueDate = dueDate; this.priority = priority; this.progress = progress; this.completed = completed;
    }

    public String getId() { return id; }
    public String getName() { return name == null ? "" : name; }
    public void setName(String n) { name = n; }
    public String getSubject() { return subject == null ? "" : subject; }
    public void setSubject(String s) { subject = s; }
    public String getDescription() { return description == null ? "" : description; }
    public void setDescription(String d) { description = d; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate d) { dueDate = d; }
    public Priority getPriority() { return priority == null ? Priority.MEDIUM : priority; }
    public void setPriority(Priority p) { priority = p; }
    public int getProgress() { return completed ? 100 : Math.max(0, Math.min(100, progress)); }
    public void setProgress(int p) { progress = Math.max(0, Math.min(100, p)); }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean c) { completed = c; if (c) progress = 100; }

    /** Days from today until the due date (negative when past). */
    public long daysLeft() { return ChronoUnit.DAYS.between(LocalDate.now(), dueDate); }
    public boolean isOverdue() { return !completed && dueDate.isBefore(LocalDate.now()); }

    public String countdownText() {
        if (completed) return "Completed";
        long d = daysLeft();
        if (d == 0) return "Due today";
        if (d == 1) return "1 day left";
        if (d > 1) return d + " days left";
        if (d == -1) return "1 day overdue";
        return (-d) + " days overdue";
    }
}
