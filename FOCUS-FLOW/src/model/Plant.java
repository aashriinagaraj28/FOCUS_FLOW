package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Plant implements Serializable {
    private static final long serialVersionUID = 1L;
    private final PlantType type;
    private final int stage;
    private final int sessionSeconds;
    private final LocalDateTime grownAt;

    public Plant(PlantType type, int stage, int sessionSeconds, LocalDateTime grownAt) {
        this.type = type; this.stage = stage; this.sessionSeconds = sessionSeconds; this.grownAt = grownAt;
    }

    public PlantType getType() { return type; }
    public int getStage() { return stage; }
    public int getSessionSeconds() { return sessionSeconds; }
    public LocalDateTime getGrownAt() { return grownAt; }
}
