package model;

import database.DatabaseManager;

public class Habit extends Activity {

    // Habit-specific fields
    private int streak;
    private int bestStreak;
    private String lastCompletedDate;

    public Habit(int id, int userId, String title, Category category,
                 int streak, int bestStreak, String lastCompletedDate,
                 String createdDate) {
        // Habits are never "permanently done" — they reset daily
        super(id, userId, title, category, createdDate, false);
        this.streak = streak;
        this.bestStreak = bestStreak;
        this.lastCompletedDate = (lastCompletedDate == null) ? "" : lastCompletedDate;
    }

    public Habit(int id, int userId, String title, Category category) {
        super(id, userId, title, category,
              java.time.LocalDate.now().toString(), false);
        this.streak = 0;
        this.bestStreak = 0;
        this.lastCompletedDate = "";
    }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }

    public String getLastCompletedDate() { return lastCompletedDate; }
    public void setLastCompletedDate(String date) { this.lastCompletedDate = date; }

    @Override
    public void markCompleted(DatabaseManager db) {
        String today = java.time.LocalDate.now().toString();

        // Only allow one completion per day
        if (!today.equals(lastCompletedDate)) {
            this.streak++;
            this.lastCompletedDate = today;

            // Track the best streak ever achieved
            if (this.streak > this.bestStreak) {
                this.bestStreak = this.streak;
            }

            db.updateHabitStreak(getId(), this.streak, this.bestStreak, today);
            db.increaseUserXp(getUserId(), 5);  // Habits give 5 XP
        }
    }

    // Helper: Check if this habit was already done today
    public boolean isDoneToday() {
        String today = java.time.LocalDate.now().toString();
        return today.equals(lastCompletedDate);
    }

    @Override
    public String getActivityType() {
        return "Habit";
    }

    @Override
    public String toString() {
        return getTitle() + " (Streak: " + streak + " days)";
    }
}
