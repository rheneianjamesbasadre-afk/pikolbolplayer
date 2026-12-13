import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

// NEW CLASS: calendar pop-up, plus small helpers for the name boxes
public class DatePicker extends Theme {
    static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    static JComboBox<String> makeSuffixBox() {
        JComboBox<String> box = new JComboBox<>(new String[]{"None", "Jr.", "Sr.", "II", "III", "IV", "V"});
        box.setBackground(FIELD);
        box.setForeground(TEXT);
        return box;
    }

    static String getSuffix(JComboBox<String> box) {
        return box.getSelectedIndex() == 0 ? "" : (String)box.getSelectedItem();
    }

    static JPanel sideBySide(JTextField left, JComboBox<String> right) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.setOpaque(false);
        p.add(left);
        p.add(right);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return p;
    }

    static JPanel makeDateBox(JTextField field) {
        field.setEditable(false);
        field.setBackground(FIELD);
        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showCalendar(field);
            }
        });
        JButton open = makeLink("▼");
        open.addActionListener(e -> showCalendar(field));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(field, BorderLayout.CENTER);
        p.add(open, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return p;
    }

    static void showCalendar(JTextField field) {
        Window owner = SwingUtilities.getWindowAncestor(field);
        JDialog d = new JDialog(owner, "Select Birthday", JDialog.ModalityType.APPLICATION_MODAL);
        LocalDate today = LocalDate.now();
        LocalDate start = field.getText().isEmpty() ? LocalDate.of(2000, 1, 1) : LocalDate.parse(field.getText(), FORMAT);

        JComboBox<String> month = new JComboBox<>(new String[]{"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"});
        JComboBox<Integer> year = new JComboBox<>();
        for (int y = today.getYear(); y >= 1900; y--) {
            year.addItem(y);
        }
        month.setSelectedIndex(start.getMonthValue() - 1);
        year.setSelectedItem(start.getYear());

        JPanel top = new JPanel(new GridLayout(1, 2, 8, 0));
        top.setOpaque(false);
        top.add(month);
        top.add(year);
        JPanel days = new JPanel(new GridLayout(7, 7, 2, 2));
        days.setOpaque(false);

        Runnable draw = () -> {
            days.removeAll();
            for (String name : new String[]{"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"}) {
                JLabel l = makeLabel(name, 12, true, LOGO);
                l.setHorizontalAlignment(JLabel.CENTER);
                days.add(l);
            }
            LocalDate first = LocalDate.of((Integer)year.getSelectedItem(), month.getSelectedIndex() + 1, 1);
            int blanks = first.getDayOfWeek().getValue() % 7;
            for (int i = 0; i < 42; i++) {
                int day = i - blanks + 1;
                if (day < 1 || day > first.lengthOfMonth()) {
                    days.add(new JLabel());
                } else {
                    LocalDate date = first.withDayOfMonth(day);
                    JButton b = new JButton(String.valueOf(day));
                    b.setMargin(new Insets(2, 2, 2, 2));
                    b.setBackground(date.equals(start) ? SAGE : FIELD);
                    b.setForeground(TEXT);
                    b.setFocusPainted(false);
                    b.setEnabled(!date.isAfter(today));
                    b.addActionListener(e -> {
                        field.setText(date.format(FORMAT));
                        d.dispose();
                    });
                    days.add(b);
                }
            }
            days.revalidate();
            days.repaint();
        };
        month.addActionListener(e -> draw.run());
        year.addActionListener(e -> draw.run());
        draw.run();

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(BG);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(top, BorderLayout.NORTH);
        content.add(days, BorderLayout.CENTER);
        content.setPreferredSize(new Dimension(320, 280));
        d.setContentPane(content);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(27, 0), 2);
        d.pack();
        d.setResizable(false);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }
}
