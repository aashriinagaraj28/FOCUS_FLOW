package model;

/** The six growth stages and the mapping from session progress to a stage. */
public final class GrowthStage {
    public static final String[] NAMES = {
        "Seed", "Sprout", "Small Plant", "Growing Plant", "Mature Plant", "Fully Grown Plant"
    };
    public static final int FULL = 5;

    private GrowthStage() { }

    /** progress is 0.0 .. 1.0 of the selected session. Stage 5 only at 100%. */
    public static int fromProgress(double p) {
        if (p >= 1.0) return 5;
        if (p < 0.10) return 0;
        if (p < 0.30) return 1;
        if (p < 0.50) return 2;
        if (p < 0.70) return 3;
        return 4;
    }

    public static String name(int stage) {
        return NAMES[Math.max(0, Math.min(5, stage))];
    }
}
