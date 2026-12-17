package manager;

import java.util.ArrayList;
import java.util.List;

/** Tiny observer support so screens refresh when data changes. */
public abstract class BaseManager {
    private final List<Runnable> listeners = new ArrayList<>();

    public void addListener(Runnable r) { listeners.add(r); }

    protected void fireChanged() {
        for (Runnable r : new ArrayList<>(listeners)) r.run();
    }
}
