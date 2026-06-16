package model;

import java.awt.Color;

public enum Priority {
    LOW("Low", new Color(0, 184, 148)),
    MEDIUM("Medium", new Color(253, 203, 110)),
    HIGH("High", new Color(255, 118, 67)),
    URGENT("Urgent", new Color(233, 69, 96));

    private final String label;
    private final Color color;

    // Enum constructor — called once for each constant above
    Priority(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() { return label; }
    public Color getColor() { return color; }

    // Safely converts a String to a Priority (returns MEDIUM if invalid)
    public static Priority fromString(String text) {
        if (text == null) return MEDIUM;
        for (Priority p : Priority.values()) {
            if (p.name().equalsIgnoreCase(text)) return p;
        }
        return MEDIUM;
    }
}
