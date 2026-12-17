package manager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Assignment;

public class AssignmentManager extends BaseManager {
    private final StorageManager storage;

    public AssignmentManager(StorageManager storage) { this.storage = storage; }

    public List<Assignment> all() { return storage.data().getAssignments(); }

    public List<Assignment> pending() {
        List<Assignment> out = new ArrayList<>();
        for (Assignment a : all()) if (!a.isCompleted()) out.add(a);
        out.sort(Comparator.comparing(Assignment::getDueDate).thenComparing(a -> a.getPriority().ordinal()));
        return out;
    }

    public List<Assignment> completed() {
        List<Assignment> out = new ArrayList<>();
        for (Assignment a : all()) if (a.isCompleted()) out.add(a);
        out.sort(Comparator.comparing(Assignment::getDueDate).reversed());
        return out;
    }

    public List<Assignment> dueOn(LocalDate d) {
        List<Assignment> out = new ArrayList<>();
        for (Assignment a : all()) if (d.equals(a.getDueDate())) out.add(a);
        return out;
    }

    /** Pending assignments sorted by deadline (overdue first), limited to n. */
    public List<Assignment> upcoming(int n) {
        List<Assignment> p = pending();
        return p.size() > n ? new ArrayList<>(p.subList(0, n)) : p;
    }

    public int total() { return all().size(); }
    public int pendingCount() { return pending().size(); }
    public int completedCount() { return completed().size(); }
    public int overdueCount() {
        int n = 0;
        for (Assignment a : all()) if (a.isOverdue()) n++;
        return n;
    }

    public void add(Assignment a) { all().add(a); changed(); }
    public void update(Assignment a) { changed(); }
    public void delete(Assignment a) { all().removeIf(x -> x.getId().equals(a.getId())); changed(); }
    public void setCompleted(Assignment a, boolean c) {
        a.setCompleted(c);
        if (!c && a.getProgress() >= 100) a.setProgress(90);
        changed();
    }

    private void changed() { storage.save(); fireChanged(); }
}
