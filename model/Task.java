package model;

import database.DatabaseManager;

public class Task extends Activity {

    // Task-specific fields (not in Activity)
    private String deadline;
    private Priority priority;

    public Task(int id, int userId, String title, String deadline,
                Priority priority, Category category,
                String createdDate, boolean isCompleted) {
        super(id, userId, title, category, createdDate, isCompleted);
        this.deadline = deadline;
        this.priority = priority;
    }

    public Task(int id, int userId, String title, String deadline,
                Priority priority, Category category) {
        super(id, userId, title, category,
              java.time.LocalDate.now().toString(), false);
        this.deadline = deadline;
        this.priority = priority;
    }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    @Override
    public void markCompleted(DatabaseManager db) {
        if (!isCompleted()) {
            setCompleted(true);
            db.updateTaskStatus(getId(), 1);
            db.increaseUserXp(getUserId(), 10);  // Tasks give 10 XP
        }
    }

    @Override
    public String getActivityType() {
        return "Task";
    }

    @Override
    public String toString() {
        return "[" + priority.getLabel() + "] " + getTitle()
             + " (Due: " + deadline + ")";
    }
}
