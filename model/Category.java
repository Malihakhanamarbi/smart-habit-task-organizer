package model;

import java.awt.Color;

public enum Category {
    WORK("Work", "[W]", new Color(116, 185, 255)),
    STUDY("Study", "[S]", new Color(162, 155, 254)),
    HEALTH("Health", "[H]", new Color(85, 239, 196)),
    PERSONAL("Personal", "[P]", new Color(253, 203, 110)),
    OTHER("Other", "[O]", new Color(178, 190, 195));

    private final String label;
    private final String icon;
    private final Color color;

    Category(String label, String icon, Color color) {
        this.label = label;
        this.icon = icon;
        this.color = color;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
    public Color getColor() { return color; }

    public static Category fromString(String text) {
        if (text == null) return OTHER;
        for (Category c : Category.values()) {
            if (c.name().equalsIgnoreCase(text)) return c;
        }
        return OTHER;
    }
}
