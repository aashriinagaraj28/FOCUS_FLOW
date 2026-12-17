package manager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Timer;
import model.AppData;
import model.FocusSession;
import model.GrowthStage;
import model.Plant;
import model.PlantType;

/** Owns the focus timer state machine and the completed-session records. */
public class FocusManager extends BaseManager {
    public enum State { IDLE, RUNNING, PAUSED, COMPLETED }
    public static final int MIN_SECONDS = 60;
    public static final int MAX_SECONDS = 12 * 3600;

    private final StorageManager storage;
    private final List<Runnable> tickListeners = new ArrayList<>();
    private final Timer timer;
    private Consumer<Plant> completionListener;

    private State state = State.IDLE;
    private PlantType plant = PlantType.SUNFLOWER;
    private int totalSeconds = 25 * 60;
    private long elapsedMs = 0;
    private long lastNanos;

    public FocusManager(StorageManager storage) {
        this.storage = storage;
        timer = new Timer(200, e -> {
            long now = System.nanoTime();
            long delta = (now - lastNanos) / 1_000_000L;
            lastNanos = now;
            advance(delta);
        });
    }

    private AppData data() { return storage.data(); }

    public void addTickListener(Runnable r) { tickListeners.add(r); }
    public void setCompletionListener(Consumer<Plant> c) { completionListener = c; }

    public State getState() { return state; }
    public PlantType getPlant() { return plant; }
    public int getTotalSeconds() { return totalSeconds; }
    public boolean isActive() { return state == State.RUNNING || state == State.PAUSED; }

    public void setPlant(PlantType p) {
        if (isActive()) return;
        plant = p;
        fireChanged();
        fireTick();
    }

    public void setDuration(int seconds) {
        if (isActive()) return;
        if (state == State.COMPLETED) { state = State.IDLE; elapsedMs = 0; }
        totalSeconds = Math.max(MIN_SECONDS, Math.min(MAX_SECONDS, seconds));
        fireChanged();
        fireTick();
    }

    public double progress() {
        if (state == State.COMPLETED) return 1.0;
        return Math.min(1.0, elapsedMs / (totalSeconds * 1000.0));
    }

    public int stage() { return state == State.COMPLETED ? GrowthStage.FULL : GrowthStage.fromProgress(progress()); }

    public int getRemainingSeconds() {
        long remainMs = totalSeconds * 1000L - elapsedMs;
        return (int) Math.max(0, (remainMs + 999) / 1000);
    }

    public void start() {
        if (isActive()) return;
        elapsedMs = 0;
        state = State.RUNNING;
        lastNanos = System.nanoTime();
        timer.start();
        fireChanged();
        fireTick();
    }

    public void pause() {
        if (state != State.RUNNING) return;
        timer.stop();
        state = State.PAUSED;
        fireChanged();
        fireTick();
    }

    public void resume() {
        if (state != State.PAUSED) return;
        state = State.RUNNING;
        lastNanos = System.nanoTime();
        timer.start();
        fireChanged();
        fireTick();
    }

    /** Abandons any session in progress. No plant is awarded. */
    public void reset() {
        timer.stop();
        state = State.IDLE;
        elapsedMs = 0;
        fireChanged();
        fireTick();
    }

    /** Moves the clock forward (called by the Swing timer; public so it can be tested). */
    public void advance(long ms) {
        if (state != State.RUNNING) return;
        elapsedMs += Math.max(0, ms);
        if (elapsedMs >= totalSeconds * 1000L) {
            complete();
        } else {
            fireTick();
        }
    }

    private void complete() {
        timer.stop();
        elapsedMs = totalSeconds * 1000L;
        state = State.COMPLETED;
        LocalDateTime now = LocalDateTime.now();
        data().getSessions().add(new FocusSession(plant, totalSeconds, totalSeconds, true, now));
        Plant grown = new Plant(plant, GrowthStage.FULL, totalSeconds, now);
        data().getPlants().add(grown);
        storage.save();
        fireChanged();
        fireTick();
        if (completionListener != null) completionListener.accept(grown);
    }

    private void fireTick() { for (Runnable r : new ArrayList<>(tickListeners)) r.run(); }

    // ---- statistics -------------------------------------------------------
    public List<Plant> getPlants() { return data().getPlants(); }
    public int totalSessions() {
        int n = 0;
        for (FocusSession s : data().getSessions()) if (s.isCompleted()) n++;
        return n;
    }
    public long totalFocusSeconds() {
        long t = 0;
        for (FocusSession s : data().getSessions()) if (s.isCompleted()) t += s.getFocusedSeconds();
        return t;
    }
    public long todayFocusSeconds() {
        long t = 0;
        LocalDate today = LocalDate.now();
        for (FocusSession s : data().getSessions())
            if (s.isCompleted() && s.getEndedAt().toLocalDate().equals(today)) t += s.getFocusedSeconds();
        return t;
    }
}
