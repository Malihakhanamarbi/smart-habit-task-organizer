package ui;

import java.awt.*;
import javax.swing.*;

public class RoundedPanel extends JPanel {

    private int cornerRadius;
    private Color gradientStart;
    private Color gradientEnd;
    private boolean drawBorder;
    private Color borderColor;

    // Constructor for solid color panels
    public RoundedPanel(int radius, Color backgroundColor) {
        super();
        this.cornerRadius = radius;
        this.gradientStart = backgroundColor;
        this.gradientEnd = null;
        this.drawBorder = false;
        setOpaque(false);
    }

    // Constructor for gradient panels
    public RoundedPanel(int radius, Color gradientStart, Color gradientEnd) {
        super();
        this.cornerRadius = radius;
        this.gradientStart = gradientStart;
        this.gradientEnd = gradientEnd;
        this.drawBorder = false;
        setOpaque(false);
    }

    // Enable a subtle border around the panel
    public void setBorderColor(Color color) {
        this.drawBorder = true;
        this.borderColor = color;
    }

        @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        if (gradientEnd != null) {
            GradientPaint gp = new GradientPaint(
                0, 0, gradientStart,
                getWidth(), 0, gradientEnd
            );
            g2.setPaint(gp);
        } else {
            g2.setColor(gradientStart);
        }

        g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                         cornerRadius, cornerRadius);

        if (drawBorder && borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                             cornerRadius, cornerRadius);
        }

        g2.dispose();
    }
}
