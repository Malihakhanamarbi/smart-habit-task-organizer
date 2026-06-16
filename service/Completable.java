package service;

import database.DatabaseManager;

public interface Completable {

    // Any completable activity must define HOW it gets completed
    void markCompleted(DatabaseManager db);

    // Any completable activity must identify WHAT type it is
    String getActivityType();
}
