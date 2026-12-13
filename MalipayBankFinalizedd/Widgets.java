import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

public class Widgets {
    static class EyeButton extends JToggleButton {
        EyeButton() {
            this.setPreferredSize(new Dimension(40, 38));
            this.setContentAreaFilled(false);
            this.setBorderPainted(false);
            this.setFocusPainted(false);
            this.setCursor(new Cursor(12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.TEXT);
            g2.setStroke(new BasicStroke(1.8F));
            int w = this.getWidth();
            int h = this.getHeight();
            g2.drawOval(w / 2 - 10, h / 2 - 6, 20, 12);
            g2.fillOval(w / 2 - 3, h / 2 - 3, 6, 6);
            if (!this.isSelected()) {
                g2.drawLine(w / 2 - 11, h / 2 + 9, w / 2 + 11, h / 2 - 9);
            }
        }
    }

    static class RoundBox extends JPanel {
        RoundBox(LayoutManager layout) {
            super(layout);
            this.setOpaque(false);
            this.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.PANEL);
            g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 18, 18);
            g2.setColor(new Color(205, 196, 180));
            g2.drawRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 18, 18);
            super.paintComponent(g);
        }
    }

    static class RoundButton extends JButton {
        boolean filled;

        RoundButton(String text, boolean filled) {
            super(text);
            this.filled = filled;
            this.setFont(new Font("SansSerif", 1, 15));
            this.setForeground(Theme.TEXT);
            this.setContentAreaFilled(false);
            this.setBorderPainted(false);
            this.setFocusPainted(false);
            this.setCursor(new Cursor(12));
            this.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            this.setPreferredSize(new Dimension(260, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (this.filled) {
                g2.setPaint(new GradientPaint(0.0F, 0.0F, new Color(166, 180, 134), 0.0F, this.getHeight(), Theme.SAGE));
                g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 14, 14);
            } else {
                g2.setColor(Theme.BG);
                g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 14, 14);
                g2.setColor(Theme.SAGE);
                g2.drawRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 14, 14);
            }

            super.paintComponent(g);
        }
    }
}
