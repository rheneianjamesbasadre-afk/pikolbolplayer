import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public abstract class Theme {
    static final Color SAGE = new Color(139, 154, 110);
    static final Color CREAM = new Color(247, 242, 235);
    static final Color BEIGE = new Color(234, 226, 214);
    static final Color LIGHT = new Color(238, 238, 238);
    static final Color BG = CREAM;
    static final Color PANEL = BEIGE;
    static final Color FIELD = LIGHT;
    static final Color LOGO = new Color(99, 112, 74);
    static final Color TEXT = new Color(48, 54, 36);
    static final Color GRAY = new Color(110, 112, 98);
    static final Color GREEN = new Color(67, 120, 70);
    static final Color RED = new Color(183, 54, 54);
    static final int PROCESS_MS = 5000;
    static final double MIN_BALANCE = 1000.0;
    static final int PIN_LENGTH = 6;
    static final float LEFT_ALIGNMENT = 0.0F;
    static final float CENTER_ALIGNMENT = 0.5F;

    static JLabel makeLabel(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", bold ? 1 : 0, size));
        l.setForeground(color);
        return l;
    }

    static JTextField makeField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    static JPasswordField makePassField() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    static void styleField(JTextField f) {
        f.setBackground(FIELD);
        f.setForeground(TEXT);
        f.setCaretColor(LOGO);
        f.setFont(new Font("SansSerif", 0, 15));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(205, 196, 180)), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        f.setPreferredSize(new Dimension(260, 38));
    }

    static void pinOnly(final JPasswordField f) {
        f.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isISOControl(c)) {
                    if (c < '0' || c > '9' || f.getPassword().length >= 6) {
                        e.consume();
                    }
                }
            }
        });
    }

    static JPanel passwordBox(JPasswordField field) {
        Widgets.EyeButton eye = new Widgets.EyeButton();
        eye.addActionListener(e -> field.setEchoChar((char)(eye.isSelected() ? '\u0000' : '•')));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(field, "Center");
        p.add(eye, "East");
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return p;
    }

    static JButton makeLink(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", 0, 12));
        b.setForeground(TEXT);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(12));
        return b;
    }

    static JPanel makeLogo(int size) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, 1));
        JLabel m = makeLabel("M", size, true, LOGO);
        JLabel n = makeLabel("MALIPAY BANK", size / 3, true, LOGO);
        m.setAlignmentX(0.5F);
        n.setAlignmentX(0.5F);
        p.add(m);
        p.add(n);
        return p;
    }

    static void addRow(JPanel p, String text, JComponent field) {
        JLabel l = makeLabel(text, 12, false, GRAY);
        l.setAlignmentX(0.0F);
        field.setAlignmentX(0.0F);
        p.add(l);
        p.add(Box.createVerticalStrut(3));
        p.add(field);
        p.add(Box.createVerticalStrut(10));
    }

    static JPanel makeColumn() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, 1));
        return p;
    }

    static JPanel page() {
        JPanel p = new JPanel();
        p.setBackground(BG);
        p.setLayout(new BoxLayout(p, 1));
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        return p;
    }

    static double readAmount(String text) {
        try {
            return Double.parseDouble(text.trim().replace(",", ""));
        } catch (NumberFormatException var2) {
            return -1.0;
        }
    }

    static String money(double value) {
        return String.format("%,.2f", value);
    }

    static String now() {
        return new SimpleDateFormat("MMM dd, yyyy hh:mm a").format(new Date());
    }
}
