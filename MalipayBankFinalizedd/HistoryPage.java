import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class HistoryPage extends Theme {
    private MalipayBank app;
    JPanel monthList = new JPanel(); // CHANGED: holds one section per month

    public HistoryPage(MalipayBank app) {
        this.app = app;
    }

    JPanel makeHistory() {
        JPanel p = page();
        p.add(makeLabel("Transaction History", 24, true, TEXT));
        p.add(Box.createVerticalStrut(14));
        this.monthList.setBackground(BG);
        this.monthList.setLayout(new BoxLayout(this.monthList, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(this.monthList);
        scroll.setAlignmentX(0.0F);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        p.add(scroll);
        return p;
    }

    void refresh() {
        ArrayList<String[]> history = this.app.user.getHistory();
        this.monthList.removeAll();
        if (history.isEmpty()) {
            this.monthList.add(makeLabel("No transactions yet.", 13, false, GRAY));
        }

        // ADDED: group the transactions by month, newest first
        Map<String, ArrayList<String[]>> months = new LinkedHashMap<>();
        for (int i = history.size() - 1; i >= 0; i--) {
            String[] h = history.get(i);
            months.computeIfAbsent(monthOf(h[1]), key -> new ArrayList<>()).add(h);
        }

        for (Map.Entry<String, ArrayList<String[]>> month : months.entrySet()) {
            this.monthList.add(makeMonth(month.getKey(), month.getValue()));
            this.monthList.add(Box.createVerticalStrut(18));
        }

        this.monthList.revalidate();
        this.monthList.repaint();
    }

    // ADDED: "Dec 10, 2026 10:54 AM" becomes "December 2026"
    String monthOf(String date) {
        try {
            return new SimpleDateFormat("MMMM yyyy").format(new SimpleDateFormat("MMM dd, yyyy hh:mm a").parse(date));
        } catch (ParseException e) {
            return "Other";
        }
    }

    // ADDED: month title, inflows and outflows, then that month's table
    JPanel makeMonth(String title, ArrayList<String[]> rows) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Ref No.", "Date", "Type", "Amount", "Balance", "Note"}, 0);
        double in = 0;
        double out = 0;
        for (String[] h : rows) {
            model.addRow(h);
            double amount = readAmount(h[3].substring(2));
            if (h[3].startsWith("+")) {
                in += amount;
            } else {
                out += amount;
            }
        }

        JPanel totals = new JPanel(new BorderLayout());
        totals.setOpaque(false);
        totals.add(makeLabel("Inflows:  + ₱" + money(in), 14, true, GREEN), BorderLayout.WEST);
        totals.add(makeLabel("Outflows:  - ₱" + money(out), 14, true, RED), BorderLayout.EAST);

        JPanel head = new JPanel(new BorderLayout(0, 6));
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        head.add(makeLabel(title, 18, true, TEXT), BorderLayout.NORTH);
        head.add(totals, BorderLayout.SOUTH);

        JTable table = makeTable(model);
        JPanel box = new JPanel(new BorderLayout());
        box.setBorder(BorderFactory.createLineBorder(new Color(205, 196, 180)));
        box.add(table.getTableHeader(), BorderLayout.NORTH);
        box.add(table, BorderLayout.CENTER);

        JPanel section = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        section.setOpaque(false);
        section.setAlignmentX(0.0F);
        section.add(head, BorderLayout.NORTH);
        section.add(box, BorderLayout.CENTER);
        return section;
    }

    // same table design as before
    JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setRowHeight(34);
        table.setGridColor(new Color(215, 206, 190));
        table.setFont(new Font("SansSerif", 0, 13));
        table.setEnabled(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        table.getTableHeader().setBackground(SAGE);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", 1, 13));
        int[] widths = new int[]{85, 140, 130, 90, 100, 90};

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer amountColor = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                this.setBackground(Theme.PANEL);
                this.setForeground(v.toString().startsWith("+") ? Theme.GREEN : Theme.RED);
                return this;
            }
        };
        table.getColumnModel().getColumn(3).setCellRenderer(amountColor);
        return table;
    }
}
