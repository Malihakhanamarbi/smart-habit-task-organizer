-- ============================================================
--  Smart Habit & Task Organizer — Database Schema
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    xp INTEGER DEFAULT 0,
    created_date TEXT DEFAULT (date('now'))
);

CREATE TABLE IF NOT EXISTS tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    deadline TEXT NOT NULL,
    priority TEXT DEFAULT 'MEDIUM',
    category TEXT DEFAULT 'OTHER',
    is_completed INTEGER DEFAULT 0,
    created_date TEXT DEFAULT (date('now')),
    FOREIGN KEY(user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS habits (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    category TEXT DEFAULT 'OTHER',
    streak INTEGER DEFAULT 0,
    best_streak INTEGER DEFAULT 0,
    last_completed_date TEXT DEFAULT '',
    created_date TEXT DEFAULT (date('now')),
    FOREIGN KEY(user_id) REFERENCES users(id)
);
