package manager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.StudyTask;

public class StudyManager extends BaseManager {
    private final StorageManager storage;

    public StudyManager(StorageManager storage) { this.storage = storage; }

    public List<StudyTask> all() { return storage.data().getTasks(); }

    public List<StudyTask> forDate(LocalDate d) {
        List<StudyTask> out = new ArrayList<>();
        for (StudyTask t : all()) if (d.equals(t.getDate())) out.add(t);
        out.sort(Comparator.comparing((StudyTask t) -> t.getStartTime().isEmpty() ? "99:99" : t.getStartTime())
                .thenComparing(StudyTask::getTitle));
        return out;
    }

    public List<StudyTask> today() { return forDate(LocalDate.now()); }

    public int completedCount(LocalDate d) {
        int n = 0;
        for (StudyTask t : forDate(d)) if (t.isCompleted()) n++;
        return n;
    }

    public void add(StudyTask t) { all().add(t); changed(); }
    public void update(StudyTask t) { changed(); }
    public void delete(StudyTask t) { all().removeIf(x -> x.getId().equals(t.getId())); changed(); }
    public void setCompleted(StudyTask t, boolean c) { t.setCompleted(c); changed(); }

    private void changed() { storage.save(); fireChanged(); }
}
