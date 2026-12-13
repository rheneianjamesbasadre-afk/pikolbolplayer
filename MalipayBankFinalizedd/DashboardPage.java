import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DashboardPage extends Theme {
    private MalipayBank app;
    JLabel welcomeLabel = makeLabel("", 22, true, TEXT);
    JLabel balanceLabel = makeLabel("", 34, true, TEXT);
    JPanel recentList = new JPanel();

    public DashboardPage(MalipayBank app) {
        this.app = app;
    }

    JPanel makeDashboard() {
        JPanel p = page();
        this.welcomeLabel.setAlignmentX(0.0F);
        p.add(this.welcomeLabel);
        p.add(Box.createVerticalStrut(16));
        Widgets.RoundBox balanceBox = new Widgets.RoundBox(new BorderLayout());
        balanceBox.setAlignmentX(0.0F);
        balanceBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, 1));
        txt.add(makeLabel("Available Balance", 14, false, TEXT));
        txt.add(this.balanceLabel);
        balanceBox.add(txt, "Center");
        p.add(balanceBox);
        p.add(Box.createVerticalStrut(16));
        JPanel quick = new JPanel(new GridLayout(1, 3, 14, 0));
        quick.setOpaque(false);
        quick.setAlignmentX(0.0F);
        quick.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        Widgets.RoundButton q1 = new Widgets.RoundButton("Transfer Money", false);
        Widgets.RoundButton q2 = new Widgets.RoundButton("Deposit Money", false);
        Widgets.RoundButton q3 = new Widgets.RoundButton("Withdraw Money", false);
        q1.addActionListener(e -> this.app.goPage("Transfer"));
        q2.addActionListener(e -> this.app.goPage("Deposit"));
        q3.addActionListener(e -> this.app.goPage("Withdraw"));
        quick.add(q1);
        quick.add(q2);
        quick.add(q3);
        p.add(quick);
        p.add(Box.createVerticalStrut(16));
        Widgets.RoundBox recent = new Widgets.RoundBox(new BorderLayout());
        recent.setAlignmentX(0.0F);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(makeLabel("Recent Transactions", 16, true, TEXT), "West");
        JButton viewAll = makeLink("View All →");
        viewAll.setForeground(LOGO);
        viewAll.addActionListener(e -> this.app.goPage("History"));
        head.add(viewAll, "East");
        recent.add(head, "North");
        this.recentList.setOpaque(false);
        this.recentList.setLayout(new BoxLayout(this.recentList, 1));
        recent.add(this.recentList, "Center");
        p.add(recent);
        return p;
    }

    void refresh() {
        Account user = this.app.user;
        this.welcomeLabel.setText("Welcome back, " + user.getFullName() + "!");
        this.balanceLabel.setText("₱ " + money(user.getBalance()));
        ArrayList<String[]> history = user.getHistory();
        this.recentList.removeAll();
        if (history.isEmpty()) {
            this.recentList.add(makeLabel("No transactions yet.", 13, false, GRAY));
        }

        int shown = 0;

        for (int i = history.size() - 1; i >= 0 && shown < 3; shown++) {
            String[] h = history.get(i);
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            // CHANGED: note is no longer shown here
            row.add(makeLabel(h[2] + "   (" + h[1] + ")", 13, false, TEXT), "West");
            row.add(makeLabel(h[3], 14, true, h[3].startsWith("+") ? GREEN : RED), "East");
            this.recentList.add(row);
            i--;
        }

        this.recentList.revalidate();
        this.recentList.repaint();
    }
}
