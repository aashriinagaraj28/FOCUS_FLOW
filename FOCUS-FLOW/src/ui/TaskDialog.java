package ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import javax.swing.*;
import manager.StudyManager;
import model.StudyTask;
import ui.components.*;

/** Add / edit dialog for a study task. */
public class TaskDialog extends ThemedDialog {
    private static final Pattern TIME = Pattern.compile("^([01]?\\d|2[0-3]):([0-5]\\d)$");

    private TaskDialog(Component parent, StudyManager mgr, StudyTask existing, LocalDate date) {
        super(SwingUtilities.getWindowAncestor(parent), existing == null ? "Add study task" : "Edit study task",
              "Plan what you will study on this day.");
        ThemedField subject = new ThemedField(28, "e.g. Mathematics");
        ThemedField title = new ThemedField(28, "e.g. Revise chapter 4");
        ThemedTextArea notes = new ThemedTextArea(3, 28, false);
        ThemedField dateField = new ThemedField(10, "yyyy-MM-dd");
        ThemedField time = new ThemedField(10, "HH:mm (optional)");
        RoundedButton done = new RoundedButton("Completed", RoundedButton.Style.SECONDARY).icon(Icons.Type.CHECK).size(13, 16, 36);
        ThemedLabel error = new ThemedLabel(" ", 12, true, ThemedLabel.Kind.DANGER);

        if (existing != null) {
            subject.setText(existing.getSubject());
            title.setText(existing.getTitle());
            notes.setText(existing.getNotes());
            dateField.setText(existing.getDate().toString());
            time.setText(existing.getStartTime());
            done.setToggled(existing.isCompleted());
        } else {
            dateField.setText(date.toString());
        }
        done.addActionListener(e -> done.setToggled(!done.isToggled()));

        addRow(labeled("Subject", subject));
        Set<String> subs = new TreeSet<>();
        for (StudyTask t : mgr.all()) if (!t.getSubject().isBlank()) subs.add(t.getSubject());
        if (!subs.isEmpty()) {
            JPanel chips = Fx.panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            int n = 0;
            for (String s : subs) {
                if (n++ >= 6) break;
                RoundedButton c = new RoundedButton(s, RoundedButton.Style.SECONDARY).size(12, 12, 26);
                c.addActionListener(e -> subject.setText(s));
                chips.add(c);
            }
            addRow(chips);
        }
        addRow(labeled("Task title", title));
        addRow(labeled("Description / notes", notes));
        JPanel dt = Fx.panel(new GridLayout(1, 2, 12, 0));
        dt.add(labeled("Date", dateField));
        dt.add(labeled("Start time", time));
        addRow(dt);
        JPanel status = Fx.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        status.add(done);
        addRow(labeled("Status", status));
        addRow(error);

        if (existing != null) {
            RoundedButton del = new RoundedButton("Delete", RoundedButton.Style.DANGER);
            del.addActionListener(e -> {
                if (confirm(this, "Delete task", "Delete \"" + existing.getTitle() + "\"?", "Delete")) {
                    mgr.delete(existing);
                    dispose();
                }
            });
            addButton(del);
        }
        RoundedButton cancel = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        RoundedButton save = new RoundedButton("Save task", RoundedButton.Style.PRIMARY);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> {
            String sub = subject.getText().trim(), ttl = title.getText().trim(), tm = time.getText().trim();
            LocalDate d;
            try {
                d = LocalDate.parse(dateField.getText().trim());
            } catch (DateTimeParseException ex) {
                error.setText("Please enter the date as yyyy-MM-dd (e.g. 2026-12-24).");
                return;
            }
            if (sub.isEmpty()) { error.setText("Please enter a subject name."); return; }
            if (ttl.isEmpty()) { error.setText("Please enter a task title."); return; }
            if (!tm.isEmpty()) {
                java.util.regex.Matcher m = TIME.matcher(tm);
                if (!m.matches()) { error.setText("Start time must look like 09:30 (or leave it empty)."); return; }
                tm = String.format("%02d:%s", Integer.parseInt(m.group(1)), m.group(2));
            }
            if (existing == null) {
                mgr.add(new StudyTask(d, sub, ttl, notes.getText().trim(), tm, done.isToggled()));
            } else {
                existing.setDate(d); existing.setSubject(sub); existing.setTitle(ttl);
                existing.setNotes(notes.getText().trim()); existing.setStartTime(tm); existing.setCompleted(done.isToggled());
                mgr.update(existing);
            }
            dispose();
        });
        addButton(cancel);
        addButton(save);
        getRootPane().setDefaultButton(save);
    }

    public static void open(Component parent, StudyManager mgr, StudyTask existing, LocalDate date) {
        new TaskDialog(parent, mgr, existing, date).showDialog();
    }
}
