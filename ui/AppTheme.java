package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/*
 * ============================================================
 *  FILE: AppTheme.java | PACKAGE: ui
 * ============================================================
 *  PURPOSE: Centralized design system. All colors, fonts, and
 *  UI helper methods are defined here. This ensures a consistent
 *  look across the entire application.
 * ============================================================
 */
public class AppTheme {

    // ─── COLOR PALETTE ─────────────────────────────────────
    public static final Color BG_DARK       = new Color(18, 18, 30);
    public static final Color BG_CARD       = new Color(25, 28, 50);
    public static final Color BG_CARD_LIGHT = new Color(32, 36, 62);
    public static final Color BG_SIDEBAR    = new Color(20, 22, 40);
    public static final Color BG_INPUT      = new Color(35, 38, 65);
    public static final Color BG_HOVER      = new Color(42, 46, 78);

    public static final Color ACCENT        = new Color(233, 69, 96);
    public static final Color ACCENT_BLUE   = new Color(86, 123, 255);
    public static final Color ACCENT_TEAL   = new Color(0, 206, 158);
    public static final Color ACCENT_PURPLE = new Color(138, 82, 232);

    public static final Color TEXT_PRIMARY   = new Color(235, 235, 250);
    public static final Color TEXT_SECONDARY = new Color(145, 148, 180);
    public static final Color TEXT_MUTED     = new Color(90, 94, 120);

    public static final Color GRADIENT_START = new Color(233, 69, 96);
    public static final Color GRADIENT_MID   = new Color(180, 62, 148);
    public static final Color GRADIENT_END   = new Color(138, 82, 232);

    public static final Color SUCCESS        = new Color(0, 206, 158);
    public static final Color WARNING        = new Color(255, 196, 56);
    public static final Color DANGER         = new Color(255, 71, 87);

    public static final Color BORDER         = new Color(50, 54, 85);
    public static final Color DIVIDER        = new Color(40, 44, 72);

    // ─── FONTS ─────────────────────────────────────────────
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADER   = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SUBHEAD  = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_QUOTE    = new Font("Segoe UI", Font.ITALIC, 12);
    public static final Font FONT_MONO     = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_JUMBO    = new Font("Segoe UI", Font.BOLD, 36);

    // ─── DIMENSIONS ────────────────────────────────────────
    public static final int CORNER_RADIUS  = 14;
    public static final int SIDEBAR_WIDTH  = 230;

    // ─── HELPER: Create a styled button ────────────────────
    public static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(bgColor);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─── HELPER: Create a small action button ──────────────
    public static JButton createSmallButton(String text, Color bgColor) {
        JButton btn = createButton(text, bgColor);
        btn.setFont(FONT_SMALL);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return btn;
    }

    // ─── HELPER: Create a styled text field ────────────────
    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_INPUT);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        // Focus highlight
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_BLUE, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
        });
        return field;
    }

    // ─── HELPER: Create a styled password field ────────────
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_INPUT);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_BLUE, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
        });
        return field;
    }

    // ─── HELPER: Create a styled label ─────────────────────
    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    // ─── HELPER: Style a JComboBox ─────────────────────────
    public static <T> void styleComboBox(JComboBox<T> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(BG_INPUT);
        combo.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        
        // Force the renderer to follow the theme colors
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? ACCENT_BLUE : BG_INPUT);
                setForeground(TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return this;
            }
        });

        // Ensure the UI doesn't override with white backgrounds
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override
                    public void paint(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(TEXT_SECONDARY);
                        int[] x = {getWidth()/2 - 5, getWidth()/2, getWidth()/2 + 5};
                        int[] y = {getHeight()/2 - 2, getHeight()/2 + 3, getHeight()/2 - 2};
                        g2.fillPolygon(x, y, 3);
                        g2.dispose();
                    }
                };
                b.setBackground(BG_INPUT);
                b.setContentAreaFilled(false);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });
    }

    // ─── HELPER: Create a themed container for dialogs ─────
    public static JPanel createThemedPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        return p;
    }

    // ─── HELPER: Style a JScrollPane ───────────────────────
    public static void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = BORDER;
                this.trackColor = BG_CARD;
            }
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }
            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }
            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                return btn;
            }
        });
    }

    // ─── HELPER: Create a divider line ─────────────────────
    public static JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(DIVIDER);
        sep.setBackground(DIVIDER);
        return sep;
    }
}