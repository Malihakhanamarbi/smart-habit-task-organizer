package ui;

import database.DatabaseManager;
import model.User;
import service.InvalidInputException;

import javax.swing.*;
import java.awt.*;

public class LoginScreen {

    private JFrame frame;
    private DatabaseManager db;

    public LoginScreen(DatabaseManager db) {
        this.db = db;
    }

    public void show() {
        if (frame != null) frame.dispose();

        frame = new JFrame("Smart Habit & Task Organizer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 520);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        // Full dark background
        JPanel bg = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // Dark bg
                g2.setColor(AppTheme.BG_DARK);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Top gradient glow
                GradientPaint glow = new GradientPaint(
                    0, 0, new Color(233, 69, 96, 50),
                    0, 180, new Color(18, 18, 30, 0));
                g2.setPaint(glow);
                g2.fillRect(0, 0, getWidth(), 180);
                g2.dispose();
            }
        };
        bg.setLayout(new GridBagLayout());

        // Center card
        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(320, 420));

        // ─── App Title ─────────────────────────────────────
        card.add(Box.createVerticalStrut(10));

        JLabel title = AppTheme.createLabel(
            "Smart Habit & Task", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);

        JLabel title2 = AppTheme.createLabel(
            "Organizer", AppTheme.FONT_TITLE, AppTheme.ACCENT);
        title2.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title2);

        card.add(Box.createVerticalStrut(6));

        JLabel sub = AppTheme.createLabel(
            "Sign in to track your progress",
            AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(sub);

        card.add(Box.createVerticalStrut(30));

        // ─── Form Fields ───────────────────────────────────
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = AppTheme.createLabel(
            "Username", AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(userLabel);
        form.add(Box.createVerticalStrut(4));

        JTextField userField = AppTheme.createTextField(20);
        userField.setMaximumSize(new Dimension(320, 42));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(userField);
        form.add(Box.createVerticalStrut(14));

        JLabel passLabel = AppTheme.createLabel(
            "Password", AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passLabel);
        form.add(Box.createVerticalStrut(4));

        JPasswordField passField = AppTheme.createPasswordField(20);
        passField.setMaximumSize(new Dimension(320, 42));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passField);
        form.add(Box.createVerticalStrut(8));

        // Status
        JLabel statusLabel = AppTheme.createLabel(
            " ", AppTheme.FONT_SMALL, AppTheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(8));

        // Sign In button — wide, prominent
        JButton loginBtn = AppTheme.createButton("Sign In", AppTheme.ACCENT);
        loginBtn.setMaximumSize(new Dimension(320, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setFont(AppTheme.FONT_HEADER);
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(10));

        // Divider with "or"
        JPanel divRow = new JPanel(new BorderLayout(8, 0));
        divRow.setOpaque(false);
        divRow.setMaximumSize(new Dimension(320, 20));
        divRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JSeparator s1 = AppTheme.createDivider();
        JSeparator s2 = AppTheme.createDivider();
        JLabel orLabel = AppTheme.createLabel("or", AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED);
        orLabel.setHorizontalAlignment(SwingConstants.CENTER);
        divRow.add(s1, BorderLayout.WEST);
        divRow.add(orLabel, BorderLayout.CENTER);
        divRow.add(s2, BorderLayout.EAST);
        // Make separators stretch
        s1.setPreferredSize(new Dimension(130, 1));
        s2.setPreferredSize(new Dimension(130, 1));
        form.add(divRow);
        form.add(Box.createVerticalStrut(10));

        // Create Account — outlined style
        JButton regBtn = AppTheme.createButton("Create Account", AppTheme.BG_INPUT);
        regBtn.setMaximumSize(new Dimension(320, 42));
        regBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(regBtn);

        card.add(form);

        card.add(Box.createVerticalGlue());

        JLabel ver = AppTheme.createLabel(
            "Java Swing + SQLite  •  OOP Final Project",
            AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED);
        ver.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(ver);
        card.add(Box.createVerticalStrut(5));

        // ─── Actions ──────────────────────────────────────
        loginBtn.addActionListener(e -> handleLogin(userField, passField, statusLabel));
        regBtn.addActionListener(e -> handleRegister(userField, passField, statusLabel));
        passField.addActionListener(e -> loginBtn.doClick());
        userField.addActionListener(e -> passField.requestFocus());

        bg.add(card);
        frame.setContentPane(bg);
        frame.setVisible(true);
        SwingUtilities.invokeLater(userField::requestFocusInWindow);
    }

    private void handleLogin(JTextField uf, JPasswordField pf, JLabel st) {
        try {
            String u = uf.getText().trim();
            String p = new String(pf.getPassword());
            validateInput(u, p);
            User user = db.loginUser(u, p);
            if (user != null) { frame.dispose(); new DashboardScreen(db, user).show(); }
            else { st.setForeground(AppTheme.DANGER); st.setText("Incorrect username or password."); }
        } catch (InvalidInputException ex) {
            st.setForeground(AppTheme.DANGER); st.setText(ex.getMessage());
        }
    }

    private void handleRegister(JTextField uf, JPasswordField pf, JLabel st) {
        try {
            String u = uf.getText().trim();
            String p = new String(pf.getPassword());
            validateInput(u, p);
            User user = db.registerUser(u, p);
            if (user != null) {
                st.setForeground(AppTheme.SUCCESS);
                st.setText("Account created! Signing in...");
                Timer t = new Timer(500, ev -> { frame.dispose(); new DashboardScreen(db, user).show(); });
                t.setRepeats(false); t.start();
            } else { st.setForeground(AppTheme.DANGER); st.setText("Username already taken."); }
        } catch (InvalidInputException ex) {
            st.setForeground(AppTheme.DANGER); st.setText(ex.getMessage());
        }
    }

    private void validateInput(String u, String p) throws InvalidInputException {
        if (u.isEmpty()) throw new InvalidInputException("Username cannot be empty.");
        if (p.isEmpty()) throw new InvalidInputException("Password cannot be empty.");
        if (u.length() < 3) throw new InvalidInputException("Username must be 3+ characters.");
        if (p.length() < 3) throw new InvalidInputException("Password must be 3+ characters.");
    }
}
