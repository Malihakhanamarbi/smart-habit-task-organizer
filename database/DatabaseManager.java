package database;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:organizer.db";
    private Connection conn;

    public DatabaseManager() {
        connect();
        initializeDatabase();
    }

    // ─── CONNECTION ────────────────────────────────────────
    private void connect() {
        try {
            conn = DriverManager.getConnection(DB_URL);
            System.out.println("[DB] Connected to database successfully.");
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Connection failed: " + e.getMessage());
        }
    }

    // ─── SCHEMA INITIALIZATION ─────────────────────────────
    private void initializeDatabase() {
        String createUsers = "CREATE TABLE IF NOT EXISTS users ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "username TEXT UNIQUE NOT NULL, "
            + "password TEXT NOT NULL, "
            + "xp INTEGER DEFAULT 0, "
            + "created_date TEXT DEFAULT (date('now')))";

        String createTasks = "CREATE TABLE IF NOT EXISTS tasks ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "user_id INTEGER NOT NULL, "
            + "title TEXT NOT NULL, "
            + "deadline TEXT NOT NULL, "
            + "priority TEXT DEFAULT 'MEDIUM', "
            + "category TEXT DEFAULT 'OTHER', "
            + "is_completed INTEGER DEFAULT 0, "
            + "created_date TEXT DEFAULT (date('now')), "
            + "FOREIGN KEY(user_id) REFERENCES users(id))";

        String createHabits = "CREATE TABLE IF NOT EXISTS habits ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "user_id INTEGER NOT NULL, "
            + "title TEXT NOT NULL, "
            + "category TEXT DEFAULT 'OTHER', "
            + "streak INTEGER DEFAULT 0, "
            + "best_streak INTEGER DEFAULT 0, "
            + "last_completed_date TEXT DEFAULT '', "
            + "created_date TEXT DEFAULT (date('now')), "
            + "FOREIGN KEY(user_id) REFERENCES users(id))";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createTasks);
            stmt.execute(createHabits);
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Could not create tables: " + e.getMessage());
        }
    }

    // ─── USER OPERATIONS ───────────────────────────────────
    public User registerUser(String username, String password) {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return loginUser(username, password);
        } catch (SQLException e) {
            return null;  // Username already exists
        }
    }

    public User loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getInt("xp")
                );
            }
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Login failed: " + e.getMessage());
        }
        return null;
    }

    // Refresh user data (get latest XP from database)
    public User refreshUser(User user) {
        return loginUser(user.getUsername(), user.getPassword());
    }

    // ─── TASK OPERATIONS ───────────────────────────────────
    public void addTask(int userId, String title, String deadline,
                        String priority, String category) {
        String sql = "INSERT INTO tasks(user_id, title, deadline, priority, category) "
                   + "VALUES(?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, title);
            pstmt.setString(3, deadline);
            pstmt.setString(4, priority);
            pstmt.setString(5, category);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Could not add task: " + e.getMessage());
        }
    }

    public List<Task> getUserTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY is_completed ASC, deadline ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(new Task(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("title"),
                    rs.getString("deadline"),
                    Priority.fromString(rs.getString("priority")),
                    Category.fromString(rs.getString("category")),
                    rs.getString("created_date"),
                    rs.getInt("is_completed") == 1
                ));
            }
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Could not load tasks: " + e.getMessage());
        }
        return tasks;
    }

    public void updateTaskStatus(int taskId, int isCompleted) {
        String sql = "UPDATE tasks SET is_completed = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, isCompleted);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
    }

    public void deleteTask(int taskId) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, taskId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
    }

    // ─── HABIT OPERATIONS ──────────────────────────────────
    public void addHabit(int userId, String title, String category) {
        String sql = "INSERT INTO habits(user_id, title, category) VALUES(?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, title);
            pstmt.setString(3, category);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Could not add habit: " + e.getMessage());
        }
    }

    public List<Habit> getUserHabits(int userId) {
        List<Habit> habits = new ArrayList<>();
        String sql = "SELECT * FROM habits WHERE user_id = ? ORDER BY streak DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                habits.add(new Habit(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("title"),
                    Category.fromString(rs.getString("category")),
                    rs.getInt("streak"),
                    rs.getInt("best_streak"),
                    rs.getString("last_completed_date"),
                    rs.getString("created_date")
                ));
            }
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Could not load habits: " + e.getMessage());
        }
        return habits;
    }

    public void updateHabitStreak(int habitId, int streak, int bestStreak,
                                  String lastCompletedDate) {
        String sql = "UPDATE habits SET streak = ?, best_streak = ?, "
                   + "last_completed_date = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, streak);
            pstmt.setInt(2, bestStreak);
            pstmt.setString(3, lastCompletedDate);
            pstmt.setInt(4, habitId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
    }

    public void deleteHabit(int habitId) {
        String sql = "DELETE FROM habits WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
    }

    // ─── XP OPERATIONS ────────────────────────────────────
    public void increaseUserXp(int userId, int points) {
        String sql = "UPDATE users SET xp = xp + ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, points);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
    }
}
