import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class Popup extends Theme {
    private JFrame owner;

    public Popup(JFrame owner) {
        this.owner = owner;
    }

    boolean popup(String title, Color accent, JComponent body, String okText, String cancelText) {
        JDialog d = new JDialog(this.owner, true);
        d.setUndecorated(true);
        boolean[] clicked = new boolean[]{false};
        Widgets.RoundButton ok = new Widgets.RoundButton(okText, true);
        ok.setPreferredSize(new Dimension(110, 38));
        ok.addActionListener(e -> {
            clicked[0] = true;
            d.dispose();
        });
        Widgets.RoundButton cancel = null;
        if (cancelText != null) {
            cancel = new Widgets.RoundButton(cancelText, false);
            cancel.setPreferredSize(new Dimension(110, 38));
            cancel.addActionListener(e -> d.dispose());
        }

        d.setContentPane(this.makePopupBox(title, accent, body, ok, cancel));
        d.getRootPane().setDefaultButton(ok);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(27, 0), 2);
        d.pack();
        d.setLocationRelativeTo(this.owner);
        d.setVisible(true);
        return clicked[0];
    }

    JPanel makePopupBox(String title, Color accent, JComponent body, JButton ok, JButton cancel) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        outer.setBorder(BorderFactory.createLineBorder(SAGE, 2));
        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(10, 8));
        outer.add(bar, "North");
        JPanel inner = new JPanel(new BorderLayout(0, 14));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        inner.add(makeLabel(title, 20, true, LOGO), "North");
        inner.add(body, "Center");
        JPanel buttons = new JPanel(new FlowLayout(2, 10, 0));
        buttons.setOpaque(false);
        if (cancel != null) {
            buttons.add(cancel);
        }

        buttons.add(ok);
        inner.add(buttons, "South");
        outer.add(inner, "Center");
        return outer;
    }

    JLabel messageBody(String text) {
        String html = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return makeLabel("<html><div style='width:300px'>" + html + "</div></html>", 14, false, TEXT);
    }

    void error(String text) {
        this.popup("Oops!", RED, this.messageBody(text), "OK", null);
    }

    void showInfo(String title, String text) {
        this.popup(title, GREEN, this.messageBody(text), "OK", null);
    }

    boolean askYesNo(String title, String text) {
        return this.popup(title, SAGE, this.messageBody(text), "Yes", "No");
    }
}
