package model;

import java.awt.Color;

/** The eight plants that can be grown in the Focus Garden. */
public enum PlantType {
    SUNFLOWER("Sunflower", new Color(205, 120, 85)),
    ROSE("Rose", new Color(186, 112, 104)),
    CACTUS("Cactus", new Color(214, 150, 100)),
    BAMBOO("Bamboo", new Color(112, 150, 128)),
    OAK_TREE("Oak Tree", new Color(170, 120, 90)),
    CHERRY_BLOSSOM("Cherry Blossom", new Color(226, 168, 176)),
    TULIP("Tulip", new Color(170, 140, 205)),
    PINE_TREE("Pine Tree", new Color(98, 128, 152));

    private final String label;
    private final Color potColor;

    PlantType(String label, Color potColor) {
        this.label = label;
        this.potColor = potColor;
    }

    public String label() { return label; }
    public Color potColor() { return potColor; }
}
