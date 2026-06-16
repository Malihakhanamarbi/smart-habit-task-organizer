package model;

public class Achievement {

        private final String name;
    private final String description;
    private final String icon;
    private boolean unlocked;

    public Achievement(String name, String description, String icon) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.unlocked = false;
    }

    // Public getters — safe, read-only access to private data
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public boolean isUnlocked() { return unlocked; }

    // Controlled setter — only allows unlocking, never re-locking
    public void unlock() {
        this.unlocked = true;
    }

    @Override
    public String toString() {
        String status = unlocked ? "UNLOCKED" : "LOCKED";
        return icon + " " + name + " [" + status + "] - " + description;
    }
}
