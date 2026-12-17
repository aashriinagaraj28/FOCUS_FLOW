package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class FocusSession implements Serializable {
    private static final long serialVersionUID = 1L;
    private final PlantType plantType;
    private final int plannedSeconds;
    private final int focusedSeconds;
    private final boolean completed;
    private final LocalDateTime endedAt;

    public FocusSession(PlantType plantType, int plannedSeconds, int focusedSeconds, boolean completed, LocalDateTime endedAt) {
        this.plantType = plantType; this.plannedSeconds = plannedSeconds;
        this.focusedSeconds = focusedSeconds; this.completed = completed; this.endedAt = endedAt;
    }

    public PlantType getPlantType() { return plantType; }
    public int getPlannedSeconds() { return plannedSeconds; }
    public int getFocusedSeconds() { return focusedSeconds; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getEndedAt() { return endedAt; }
}
