package model;

import service.Completable;
import database.DatabaseManager;

public abstract class Activity implements Completable {

    private int id;
    private int userId;
    private String title;
    private Category category;
    private String createdDate;
    private boolean completed;

    // Constructor for child classes to initialize shared fields

    public Activity(int id, int userId, String title, Category category,
                    String createdDate, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.category = category;
        this.createdDate = createdDate;
        this.completed = completed;
    }

    // Abstract methods to be implemented by child classes

    @Override
    public abstract void markCompleted(DatabaseManager db);

    @Override
    public abstract String getActivityType();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getCreatedDate() { return createdDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
