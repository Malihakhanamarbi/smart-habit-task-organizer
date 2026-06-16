package model;

public class User {

        private int id;
    private String username;
    private String password;
    private int xp;

    // Constructor
    public User(int id, String username, String password, int xp) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.xp = xp;
    }

        public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getXp() { return xp; }
    public void setXp(int xp) {
                if (xp >= 0) {
            this.xp = xp;
        }
    }

    /*
     * COMPUTED PROPERTY — getLevel()
     * The level is NOT stored anywhere. It is calculated from XP
     * using a formula. Every time you call getLevel(), it runs
     * this logic. This is a smart use of encapsulation.
     *
     * XP Thresholds:
     *   Level 1:  0 XP    |  Level 6:  500 XP
     *   Level 2:  50 XP   |  Level 7:  750 XP
     *   Level 3:  120 XP  |  Level 8:  1000 XP
     *   Level 4:  200 XP  |  Level 9:  1500 XP
     *   Level 5:  350 XP  |  Level 10: 2000 XP
     */
    public int getLevel() {
        int[] thresholds = {0, 50, 120, 200, 350, 500, 750, 1000, 1500, 2000};
        int level = 1;
        for (int i = 0; i < thresholds.length; i++) {
            if (xp >= thresholds[i]) {
                level = i + 1;
            }
        }
        return Math.min(level, 10);
    }

    /*
     * COMPUTED PROPERTY — getRankTitle()
     * Returns a fun rank name based on the level.
     */
    public String getRankTitle() {
        int level = getLevel();
        if (level <= 2) return "Beginner";
        if (level <= 4) return "Apprentice";
        if (level <= 6) return "Achiever";
        if (level <= 8) return "Master";
        return "Grandmaster";
    }

    /*
     * Returns the XP needed to reach the next level.
     * Useful for displaying a progress bar.
     */
    public int getXpForCurrentLevel() {
        int[] thresholds = {0, 50, 120, 200, 350, 500, 750, 1000, 1500, 2000};
        int level = getLevel();
        if (level >= 10) return thresholds[9];
        return thresholds[level - 1];
    }

    public int getXpForNextLevel() {
        int[] thresholds = {0, 50, 120, 200, 350, 500, 750, 1000, 1500, 2000};
        int level = getLevel();
        if (level >= 10) return thresholds[9];
        return thresholds[level];
    }

    @Override
    public String toString() {
        return username + " [Level " + getLevel() + " - " + getRankTitle() + "] XP: " + xp;
    }
}
