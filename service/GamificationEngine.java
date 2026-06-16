package service;

import model.Achievement;
import model.Task;
import model.Habit;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class GamificationEngine {

    /*
     * Evaluates all possible achievements and returns the list
     * with unlocked status set based on the user's actual data.
     *
     * This method is called every time the dashboard loads to
     * show which badges the user has earned.
     */
    public static List<Achievement> evaluateAchievements(
            User user, List<Task> tasks, List<Habit> habits) {

        List<Achievement> achievements = new ArrayList<>();

        // Count completed tasks
        int completedTasks = 0;
        for (Task t : tasks) {
            if (t.isCompleted()) completedTasks++;
        }

        // Find best streak among all habits
        int bestStreak = 0;
        for (Habit h : habits) {
            if (h.getBestStreak() > bestStreak) {
                bestStreak = h.getBestStreak();
            }
        }

        // Define achievements and check conditions
        Achievement firstStep = new Achievement(
            "First Step", "Complete your first task", "*");
        if (completedTasks >= 1) firstStep.unlock();
        achievements.add(firstStep);

        Achievement taskMaster = new Achievement(
            "Task Master", "Complete 10 tasks", "#");
        if (completedTasks >= 10) taskMaster.unlock();
        achievements.add(taskMaster);

        Achievement streakStarter = new Achievement(
            "Streak Starter", "Reach a 3-day streak", "~");
        if (bestStreak >= 3) streakStarter.unlock();
        achievements.add(streakStarter);

        Achievement weekWarrior = new Achievement(
            "Week Warrior", "Reach a 7-day streak", "!");
        if (bestStreak >= 7) weekWarrior.unlock();
        achievements.add(weekWarrior);

        Achievement dedicated = new Achievement(
            "Dedicated", "Reach a 30-day streak", "@");
        if (bestStreak >= 30) dedicated.unlock();
        achievements.add(dedicated);

        Achievement centurion = new Achievement(
            "Centurion", "Earn 100 XP", "+");
        if (user.getXp() >= 100) centurion.unlock();
        achievements.add(centurion);

        Achievement legend = new Achievement(
            "Legend", "Reach Level 5", "$");
        if (user.getLevel() >= 5) legend.unlock();
        achievements.add(legend);

        Achievement grandmaster = new Achievement(
            "Grandmaster", "Reach Level 10", "&");
        if (user.getLevel() >= 10) grandmaster.unlock();
        achievements.add(grandmaster);

        return achievements;
    }

    /*
     * Returns a progress summary string for display.
     */
    public static String getProgressSummary(User user, List<Task> tasks, List<Habit> habits) {
        int completedTasks = 0;
        int totalTasks = tasks.size();
        for (Task t : tasks) {
            if (t.isCompleted()) completedTasks++;
        }

        int bestStreak = 0;
        for (Habit h : habits) {
            if (h.getBestStreak() > bestStreak) {
                bestStreak = h.getBestStreak();
            }
        }

        List<Achievement> achievements = evaluateAchievements(user, tasks, habits);
        int unlockedCount = 0;
        for (Achievement a : achievements) {
            if (a.isUnlocked()) unlockedCount++;
        }

        return String.format(
            "Tasks: %d/%d done | Best Streak: %d days | Badges: %d/%d",
            completedTasks, totalTasks, bestStreak,
            unlockedCount, achievements.size()
        );
    }
}
