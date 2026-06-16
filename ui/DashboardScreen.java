package ui;

import database.DatabaseManager;
import model.*;
import service.*;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class DashboardScreen {

    private JFrame frame;
    private DatabaseManager db;
    private User currentUser;
    private QuoteProvider quoteProvider;

    public DashboardScreen(DatabaseManager db, User user) {
        this.db = db;
        this.currentUser = user;
        this.quoteProvider = new MotivationalQuotes();
    }

    public void show() {
        if (frame != null) frame.dispose();
        currentUser = db.refreshUser(currentUser);

        frame = new JFrame("Smart Habit & Task Organizer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(980, 660);
        frame.setLocationRelativeTo(null);
        frame.setMinimumSize(new Dimension(860, 550));

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(AppTheme.BG_DARK);

        List<Task> allTasks = db.getUserTasks(currentUser.getId());
        List<Habit> allHabits = db.getUserHabits(currentUser.getId());

        // ═══ SIDEBAR ═══════════════════════════════════════
        root.add(buildSidebar(allTasks, allHabits), BorderLayout.WEST);

        // ═══ MAIN AREA ════════════════════════════════════
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(AppTheme.BG_DARK);

        // Top: Welcome + quote
        JPanel topBar = new JPanel(new BorderLayout(0, 2));
        topBar.setBackground(AppTheme.BG_DARK);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel welcome = AppTheme.createLabel(
            "Good " + getTimeGreeting() + ", " + currentUser.getUsername(),
            AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
        topBar.add(welcome, BorderLayout.NORTH);

        JLabel quote = AppTheme.createLabel(
            quoteProvider.getRandomQuote(),
            AppTheme.FONT_QUOTE, AppTheme.TEXT_MUTED);
        topBar.add(quote, BorderLayout.SOUTH);
        main.add(topBar, BorderLayout.NORTH);

        // Center: Two list panels
        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setBackground(AppTheme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        DefaultListModel<Task> taskModel = new DefaultListModel<>();
        for (Task t : allTasks) if (!t.isCompleted()) taskModel.addElement(t);

        JList<Task> taskList = new JList<>(taskModel);
        taskList.setCellRenderer(new TaskRenderer());
        styleList(taskList);

        DefaultListModel<Habit> habitModel = new DefaultListModel<>();
        for (Habit h : allHabits) habitModel.addElement(h);

        JList<Habit> habitList = new JList<>(habitModel);
        habitList.setCellRenderer(new HabitRenderer());
        styleList(habitList);

        int pending = taskModel.getSize();
        center.add(buildSection("Tasks", pending + " pending", taskList,
            "No pending tasks — add one below!"));
        center.add(buildSection("Habits", allHabits.size() + " tracked", habitList,
            "No habits yet — start tracking!"));

        main.add(center, BorderLayout.CENTER);

        // Bottom buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        btns.setBackground(AppTheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton bAdd  = AppTheme.createButton("+ Add Task", AppTheme.ACCENT);
        JButton bHab  = AppTheme.createButton("+ Add Habit", AppTheme.ACCENT_BLUE);
        JButton bDone = AppTheme.createButton("Mark Done", AppTheme.ACCENT_TEAL);
        JButton bDel  = AppTheme.createButton("Delete", new Color(90, 40, 50));
        JButton bBdg  = AppTheme.createButton("Badges", AppTheme.ACCENT_PURPLE);
        JButton bExp  = AppTheme.createButton("Export", new Color(50, 70, 110));
        JButton bOut  = AppTheme.createButton("Logout", AppTheme.TEXT_MUTED);

        btns.add(bAdd); btns.add(bHab); btns.add(bDone);
        btns.add(bDel); btns.add(bBdg); btns.add(bExp); btns.add(bOut);
        main.add(btns, BorderLayout.SOUTH);

        root.add(main, BorderLayout.CENTER);

        // ═══ ACTIONS ═══════════════════════════════════════
        bAdd.addActionListener(e -> addTaskDialog());
        bHab.addActionListener(e -> addHabitDialog());

        bDone.addActionListener(e -> {
            Task selT = taskList.getSelectedValue();
            Habit selH = habitList.getSelectedValue();
            if (selT == null && selH == null) { warn("Select an item first."); return; }

                        Activity item = (selT != null) ? selT : selH;
            item.markCompleted(db);
            int xp = item.getActivityType().equals("Task") ? 10 : 5;
            ok(item.getActivityType() + " done! +" + xp + " XP"); refresh();
        });

        bDel.addActionListener(e -> {
            Task selT = taskList.getSelectedValue();
            Habit selH = habitList.getSelectedValue();
            if (selT == null && selH == null) { warn("Select an item first."); return; }
            if (JOptionPane.showConfirmDialog(frame, "Delete this item?",
                    "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (selT != null) db.deleteTask(selT.getId());
                else db.deleteHabit(selH.getId());
                refresh();
            }
        });

        bBdg.addActionListener(e -> showBadges(allTasks, allHabits));
        bExp.addActionListener(e -> exportReport(allTasks, allHabits));
        bOut.addActionListener(e -> { frame.dispose(); new LoginScreen(db).show(); });

        frame.setContentPane(root);
        frame.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════
    private JPanel buildSidebar(List<Task> tasks, List<Habit> habits) {
        JPanel sb = new JPanel();
        sb.setBackground(AppTheme.BG_SIDEBAR);
        sb.setPreferredSize(new Dimension(210, 0));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.BORDER));

        sb.add(Box.createVerticalStrut(20));

        // Avatar
        JPanel avRow = centered();
        avRow.setMaximumSize(new Dimension(300, 60));
        String ini = currentUser.getUsername().substring(0, 1).toUpperCase();
        JLabel av = new JLabel(ini, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, AppTheme.ACCENT, 50, 50, AppTheme.ACCENT_PURPLE);
                g2.setPaint(gp);
                g2.fillOval(0, 0, 50, 50);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        av.setFont(new Font("Segoe UI", Font.BOLD, 22));
        av.setForeground(Color.WHITE);
        av.setPreferredSize(new Dimension(50, 50));
        avRow.add(av);
        sb.add(avRow);
        sb.add(Box.createVerticalStrut(8));

        addCentered(sb, currentUser.getUsername(), AppTheme.FONT_HEADER, AppTheme.TEXT_PRIMARY);
        addCentered(sb, "Lv." + currentUser.getLevel() + " " + currentUser.getRankTitle(),
            AppTheme.FONT_SMALL, AppTheme.ACCENT_PURPLE);

        sb.add(Box.createVerticalStrut(12));

        // XP bar
        JPanel xpPanel = new JPanel();
        xpPanel.setOpaque(false);
        xpPanel.setLayout(new BoxLayout(xpPanel, BoxLayout.Y_AXIS));
        xpPanel.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        xpPanel.setMaximumSize(new Dimension(300, 35));

        int xp = currentUser.getXp();
        int base = currentUser.getXpForCurrentLevel();
        int next = currentUser.getXpForNextLevel();
        int pct = (next > base) ? (int)(100.0 * (xp - base) / (next - base)) : 100;

        addLeft(xpPanel, xp + " / " + next + " XP", AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(Math.min(pct, 100));
        bar.setForeground(AppTheme.ACCENT_TEAL);
        bar.setBackground(AppTheme.BG_INPUT);
        bar.setBorderPainted(false);
        bar.setMaximumSize(new Dimension(300, 6));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        xpPanel.add(Box.createVerticalStrut(3));
        xpPanel.add(bar);
        sb.add(xpPanel);

        sb.add(Box.createVerticalStrut(16));
        sb.add(divider());
        sb.add(Box.createVerticalStrut(12));

        // Stats
        int done = 0; for (Task t : tasks) if (t.isCompleted()) done++;
        int best = 0; for (Habit h : habits) if (h.getBestStreak() > best) best = h.getBestStreak();
        int todayH = 0; for (Habit h : habits) if (h.isDoneToday()) todayH++;

        statRow(sb, "Tasks Done", done + " / " + tasks.size());
        statRow(sb, "Best Streak", best + " days");
        statRow(sb, "Habits Today", todayH + " / " + habits.size());
        statRow(sb, "Total XP", String.valueOf(xp));

        sb.add(Box.createVerticalGlue());
        addCentered(sb, "Habit & Task Organizer", AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED);
        sb.add(Box.createVerticalStrut(10));

        return sb;
    }

    // ═══════════════════════════════════════════════════════
    //  LIST SECTION builder
    // ═══════════════════════════════════════════════════════
    private <T> JPanel buildSection(String title, String badge,
                                     JList<T> list, String emptyMsg) {
        RoundedPanel p = new RoundedPanel(12, AppTheme.BG_CARD);
        p.setBorderColor(AppTheme.BORDER);
        p.setLayout(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.add(AppTheme.createLabel(title, AppTheme.FONT_HEADER, AppTheme.TEXT_PRIMARY),
                BorderLayout.WEST);
        hdr.add(AppTheme.createLabel(badge, AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED),
                BorderLayout.EAST);
        p.add(hdr, BorderLayout.NORTH);

        if (list.getModel().getSize() == 0) {
            JLabel emp = AppTheme.createLabel(emptyMsg, AppTheme.FONT_BODY, AppTheme.TEXT_MUTED);
            emp.setHorizontalAlignment(SwingConstants.CENTER);
            emp.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));
            p.add(emp, BorderLayout.CENTER);
        } else {
            JScrollPane sp = new JScrollPane(list);
            AppTheme.styleScrollPane(sp);
            p.add(sp, BorderLayout.CENTER);
        }
        return p;
    }

    // ═══════════════════════════════════════════════════════
    //  CUSTOM CELL RENDERERS
    // ═══════════════════════════════════════════════════════

    private class TaskRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index,
                boolean sel, boolean focus) {
            Task t = (Task) value;
            String today = LocalDate.now().toString();
            boolean overdue = t.getDeadline().compareTo(today) < 0;
            boolean dueToday = t.getDeadline().equals(today);

            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBackground(sel ? new Color(86, 123, 255, 35) : AppTheme.BG_CARD);
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.DIVIDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

            JLabel dot = new JLabel(" ") {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(t.getPriority().getColor());
                    g2.fillOval(2, getHeight() / 2 - 5, 10, 10);
                    g2.dispose();
                }
            };
            dot.setPreferredSize(new Dimension(14, 14));
            row.add(dot, BorderLayout.WEST);

            JPanel textPanel = new JPanel(new BorderLayout(0, 1));
            textPanel.setOpaque(false);

            JLabel titleLbl = new JLabel(t.getTitle());
            titleLbl.setFont(AppTheme.FONT_BOLD);
            titleLbl.setForeground(overdue ? AppTheme.DANGER :
                dueToday ? AppTheme.WARNING : AppTheme.TEXT_PRIMARY);
            textPanel.add(titleLbl, BorderLayout.NORTH);

            String detail = t.getPriority().getLabel() + "  •  "
                + t.getCategory().getLabel() + "  •  Due: " + t.getDeadline();
            if (overdue) detail += "  OVERDUE!";
            else if (dueToday) detail += "  TODAY";

            JLabel detailLbl = new JLabel(detail);
            detailLbl.setFont(AppTheme.FONT_SMALL);
            detailLbl.setForeground(AppTheme.TEXT_MUTED);
            textPanel.add(detailLbl, BorderLayout.SOUTH);

            row.add(textPanel, BorderLayout.CENTER);
            return row;
        }
    }

    private class HabitRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index,
                boolean sel, boolean focus) {
            Habit h = (Habit) value;

            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBackground(sel ? new Color(86, 123, 255, 35) : AppTheme.BG_CARD);
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.DIVIDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

            Color dotColor = h.isDoneToday() ? AppTheme.SUCCESS : AppTheme.WARNING;
            JLabel dot = new JLabel(" ") {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(dotColor);
                    g2.fillOval(2, getHeight() / 2 - 5, 10, 10);
                    g2.dispose();
                }
            };
            dot.setPreferredSize(new Dimension(14, 14));
            row.add(dot, BorderLayout.WEST);

            JPanel textPanel = new JPanel(new BorderLayout(0, 1));
            textPanel.setOpaque(false);

            JLabel titleLbl = new JLabel(h.getTitle());
            titleLbl.setFont(AppTheme.FONT_BOLD);
            titleLbl.setForeground(h.isDoneToday() ? AppTheme.SUCCESS : AppTheme.TEXT_PRIMARY);
            textPanel.add(titleLbl, BorderLayout.NORTH);

            String detail = h.isDoneToday() ? "Done today!" :
                "Streak: " + h.getStreak() + " days";
            detail += "  •  Best: " + h.getBestStreak() + "  •  " + h.getCategory().getLabel();

            JLabel detailLbl = new JLabel(detail);
            detailLbl.setFont(AppTheme.FONT_SMALL);
            detailLbl.setForeground(AppTheme.TEXT_MUTED);
            textPanel.add(detailLbl, BorderLayout.SOUTH);

            row.add(textPanel, BorderLayout.CENTER);
            return row;
        }
    }

    // ═══════════════════════════════════════════════════════
    //  FULLY THEMED DIALOGS
    // ═══════════════════════════════════════════════════════

    private void addTaskDialog() {
        JDialog dialog = new JDialog(frame, "Add Task", true);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JPanel p = AppTheme.createThemedPanel();
        p.setLayout(new GridLayout(4, 2, 10, 12));
        
        JTextField tf = AppTheme.createTextField(15);
        JTextField df = AppTheme.createTextField(15);
        df.setText(LocalDate.now().toString());
        JComboBox<String> pr = new JComboBox<>(new String[]{"LOW","MEDIUM","HIGH","URGENT"});
        AppTheme.styleComboBox(pr); pr.setSelectedIndex(1);
        JComboBox<String> ct = new JComboBox<>(new String[]{"WORK","STUDY","HEALTH","PERSONAL","OTHER"});
        AppTheme.styleComboBox(ct);
        
        p.add(lbl("Title")); p.add(tf);
        p.add(lbl("Deadline")); p.add(df);
        p.add(lbl("Priority")); p.add(pr);
        p.add(lbl("Category")); p.add(ct);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        btnBar.setBackground(AppTheme.BG_SIDEBAR);
        JButton cancel = AppTheme.createButton("Cancel", AppTheme.BG_INPUT);
        JButton save = AppTheme.createButton("Save Task", AppTheme.ACCENT);
        
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            if (tf.getText().trim().isEmpty()) { warn("Title is required!"); return; }
            db.addTask(currentUser.getId(), tf.getText().trim(), df.getText().trim(),
                (String) pr.getSelectedItem(), (String) ct.getSelectedItem());
            dialog.dispose(); refresh();
        });

        btnBar.add(cancel); btnBar.add(save);
        dialog.add(p, BorderLayout.CENTER);
        dialog.add(btnBar, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private void addHabitDialog() {
        JDialog dialog = new JDialog(frame, "Add Habit", true);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JPanel p = AppTheme.createThemedPanel();
        p.setLayout(new GridLayout(2, 2, 10, 12));
        
        JTextField tf = AppTheme.createTextField(15);
        JComboBox<String> ct = new JComboBox<>(new String[]{"WORK","STUDY","HEALTH","PERSONAL","OTHER"});
        AppTheme.styleComboBox(ct);
        
        p.add(lbl("Habit Name")); p.add(tf);
        p.add(lbl("Category")); p.add(ct);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        btnBar.setBackground(AppTheme.BG_SIDEBAR);
        JButton cancel = AppTheme.createButton("Cancel", AppTheme.BG_INPUT);
        JButton save = AppTheme.createButton("Create Habit", AppTheme.ACCENT_BLUE);
        
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            if (tf.getText().trim().isEmpty()) { warn("Name is required!"); return; }
            db.addHabit(currentUser.getId(), tf.getText().trim(), (String) ct.getSelectedItem());
            dialog.dispose(); refresh();
        });

        btnBar.add(cancel); btnBar.add(save);
        dialog.add(p, BorderLayout.CENTER);
        dialog.add(btnBar, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private void showBadges(List<Task> tasks, List<Habit> habits) {
        List<Achievement> achs = GamificationEngine.evaluateAchievements(currentUser, tasks, habits);
        StringBuilder sb = new StringBuilder();
        sb.append("  ACHIEVEMENT BADGES\n  ───────────────────\n\n");
        int u = 0;
        for (Achievement a : achs) {
            boolean on = a.isUnlocked(); if (on) u++;
            sb.append(on ? "  [*] " : "  [ ] ").append(a.getName()).append("\n");
            sb.append("      ").append(a.getDescription()).append("\n\n");
        }
        sb.append("  ───────────────────\n  Unlocked: ").append(u).append("/").append(achs.size());
        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(AppTheme.FONT_MONO); ta.setEditable(false);
        ta.setForeground(AppTheme.TEXT_PRIMARY); ta.setBackground(AppTheme.BG_CARD);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(360, 320));
        JOptionPane.showMessageDialog(frame, sp, "Badges", JOptionPane.PLAIN_MESSAGE);
    }

    private void exportReport(List<Task> tasks, List<Habit> habits) {
        String fn = currentUser.getUsername() + "_report.txt";
        try (BufferedWriter w = new BufferedWriter(new FileWriter(fn))) {
            w.write("=== SMART HABIT & TASK ORGANIZER — REPORT ===\n\n");
            w.write("User: " + currentUser.getUsername() + "\n");
            w.write("Level: " + currentUser.getLevel() + " (" + currentUser.getRankTitle() + ")\n");
            w.write("XP: " + currentUser.getXp() + " | Date: " + LocalDate.now() + "\n\n");
            w.write("--- COMPLETED TASKS ---\n");
            int c = 0;
            for (Task t : tasks) if (t.isCompleted()) { w.write("[DONE] " + t.getTitle() + " | " + t.getPriority().getLabel() + "\n"); c++; }
            if (c == 0) w.write("None yet.\n");
            w.write("\n--- PENDING TASKS ---\n");
            c = 0;
            for (Task t : tasks) if (!t.isCompleted()) { w.write("[ ] " + t.getTitle() + " | Due: " + t.getDeadline() + "\n"); c++; }
            if (c == 0) w.write("All done!\n");
            w.write("\n--- HABITS ---\n");
            for (Habit h : habits) w.write(h.getTitle() + " | Streak: " + h.getStreak() + " | Best: " + h.getBestStreak() + "\n");
            w.write("\n--- BADGES ---\n");
            for (Achievement a : GamificationEngine.evaluateAchievements(currentUser, tasks, habits))
                w.write((a.isUnlocked() ? "[*] " : "[ ] ") + a.getName() + "\n");
            ok("Report saved: " + fn);
        } catch (IOException ex) { warn("Error: " + ex.getMessage()); }
    }

    // ═══ HELPERS ═══════════════════════════════════════════
    private void refresh() { show(); }
    private void ok(String m) { JOptionPane.showMessageDialog(frame, m, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private void warn(String m) { JOptionPane.showMessageDialog(frame, m, "Warning", JOptionPane.WARNING_MESSAGE); }
    private JLabel lbl(String t) { return AppTheme.createLabel(t, AppTheme.FONT_BODY, AppTheme.TEXT_PRIMARY); }

    private <T> void styleList(JList<T> list) {
        list.setBackground(AppTheme.BG_CARD);
        list.setSelectionBackground(new Color(86, 123, 255, 35));
        list.setFixedCellHeight(52);
    }

    private String getTimeGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "morning";
        if (hour < 17) return "afternoon";
        return "evening";
    }

    private JPanel centered() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setOpaque(false); return p;
    }

    private void addCentered(JPanel parent, String text, Font font, Color color) {
        JLabel l = AppTheme.createLabel(text, font, color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        parent.add(l);
    }

    private void addLeft(JPanel parent, String text, Font font, Color color) {
        JLabel l = AppTheme.createLabel(text, font, color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(l);
    }

    private void statRow(JPanel parent, String label, String value) {
        JPanel r = new JPanel(new BorderLayout());
        r.setOpaque(false);
        r.setBorder(BorderFactory.createEmptyBorder(3, 20, 3, 20));
        r.setMaximumSize(new Dimension(300, 24));
        r.add(AppTheme.createLabel(label, AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED), BorderLayout.WEST);
        r.add(AppTheme.createLabel(value, AppTheme.FONT_BOLD, AppTheme.TEXT_PRIMARY), BorderLayout.EAST);
        parent.add(r);
    }

    private JSeparator divider() {
        JSeparator s = AppTheme.createDivider();
        s.setMaximumSize(new Dimension(170, 1));
        return s;
    }
}
