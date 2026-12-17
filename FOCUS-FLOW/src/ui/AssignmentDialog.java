package ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import manager.AssignmentManager;
import model.Assignment;
import model.Assignment.Priority;
import ui.components.*;

/** Add / edit dialog for an assignment. */
public class AssignmentDialog extends ThemedDialog {
    private Priority priority = Priority.MEDIUM;

    private AssignmentDialog(Component parent, AssignmentManager mgr, Assignment existing, LocalDate date) {
        super(SwingUtilities.getWindowAncestor(parent), existing == null ? "Add assignment" : "Edit assignment",
              "Track the deadline, priority and your progress.");
        ThemedField name = new ThemedField(28, "e.g. Physics lab report");
        ThemedField subject = new ThemedField(28, "e.g. Physics");
        ThemedTextArea desc = new ThemedTextArea(3, 28, false);
        ThemedField due = new ThemedField(10, "yyyy-MM-dd");
        ProgressSlider slider = new ProgressSlider(0);
        ThemedLabel pct = new ThemedLabel("0%", 14, true, ThemedLabel.Kind.ACCENT);
        RoundedButton done = new RoundedButton("Completed", RoundedButton.Style.SECONDARY).icon(Icons.Type.CHECK).size(13, 16, 36);
        ThemedLabel error = new ThemedLabel(" ", 12, true, ThemedLabel.Kind.DANGER);

        RoundedButton[] pri = new RoundedButton[3];
        for (Priority p : Priority.values()) {
            RoundedButton b = new RoundedButton(p.label(), RoundedButton.Style.SECONDARY).size(13, 16, 34);
            pri[p.ordinal()] = b;
            b.addActionListener(e -> { priority = p; for (int i = 0; i < 3; i++) pri[i].setToggled(i == p.ordinal()); });
        }

        if (existing != null) {
            name.setText(existing.getName()); subject.setText(existing.getSubject());
            desc.setText(existing.getDescription()); due.setText(existing.getDueDate().toString());
            priority = existing.getPriority(); slider.setValue(existing.getProgress());
            done.setToggled(existing.isCompleted());
        } else {
            due.setText(date.toString());
        }
        pri[priority.ordinal()].setToggled(true);
        pct.setText(slider.getValue() + "%");
        slider.setOnChange(() -> pct.setText(slider.getValue() + "%"));
        done.addActionListener(e -> {
            done.setToggled(!done.isToggled());
            if (done.isToggled()) slider.setValue(100);
        });

        addRow(labeled("Assignment name", name));
        JPanel sd = Fx.panel(new GridLayout(1, 2, 12, 0));
        sd.add(labeled("Subject", subject));
        sd.add(labeled("Submission date", due));
        addRow(sd);
        addRow(labeled("Description", desc));
        JPanel pr = Fx.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (RoundedButton b : pri) pr.add(b);
        addRow(labeled("Priority", pr));
        JPanel prog = Fx.panel(new BorderLayout(10, 0));
        prog.add(slider, BorderLayout.CENTER);
        prog.add(pct, BorderLayout.EAST);
        addRow(labeled("Progress", prog));
        JPanel st = Fx.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        st.add(done);
        addRow(labeled("Status", st));
        addRow(error);

        if (existing != null) {
            RoundedButton del = new RoundedButton("Delete", RoundedButton.Style.DANGER);
            del.addActionListener(e -> {
                if (confirm(this, "Delete assignment", "Delete \"" + existing.getName() + "\"?", "Delete")) {
                    mgr.delete(existing);
                    dispose();
                }
            });
            addButton(del);
        }
        RoundedButton cancel = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        RoundedButton save = new RoundedButton("Save assignment", RoundedButton.Style.PRIMARY);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> {
            String n = name.getText().trim(), s = subject.getText().trim();
            if (n.isEmpty()) { error.setText("Please enter the assignment name."); return; }
            if (s.isEmpty()) { error.setText("Please enter the subject."); return; }
            LocalDate d;
            try {
                d = LocalDate.parse(due.getText().trim());
            } catch (DateTimeParseException ex) {
                error.setText("Please enter the submission date as yyyy-MM-dd.");
                return;
            }
            boolean complete = done.isToggled();
            if (existing == null) {
                mgr.add(new Assignment(n, s, desc.getText().trim(), d, priority, slider.getValue(), complete));
            } else {
                existing.setName(n); existing.setSubject(s); existing.setDescription(desc.getText().trim());
                existing.setDueDate(d); existing.setPriority(priority); existing.setProgress(slider.getValue());
                existing.setCompleted(complete);
                if (!complete && existing.getProgress() >= 100 && slider.getValue() < 100) existing.setProgress(slider.getValue());
                mgr.update(existing);
            }
            dispose();
        });
        addButton(cancel);
        addButton(save);
        getRootPane().setDefaultButton(save);
    }

    public static void open(Component parent, AssignmentManager mgr, Assignment existing, LocalDate date) {
        new AssignmentDialog(parent, mgr, existing, date).showDialog();
    }
}
