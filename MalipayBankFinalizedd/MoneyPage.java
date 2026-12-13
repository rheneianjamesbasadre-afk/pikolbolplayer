import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class MoneyPage extends Theme {
    private MalipayBank app;
    private Popup popup;
    JLabel moneyTitle = makeLabel("", 24, true, TEXT);
    JLabel moneyHint = makeLabel("", 13, false, GRAY);
    JTextField moneyAmount = makeField();
    String moneyMode = "Deposit";

    public MoneyPage(MalipayBank app) {
        this.app = app;
        this.popup = app.popup;
    }

    JPanel makeMoney() {
        JPanel p = page();
        JPanel tabs = new JPanel(new FlowLayout(0, 10, 0));
        tabs.setOpaque(false);
        tabs.setAlignmentX(0.0F);
        tabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        Widgets.RoundButton t1 = new Widgets.RoundButton("Deposit", false);
        Widgets.RoundButton t2 = new Widgets.RoundButton("Withdraw", false);
        t1.setPreferredSize(new Dimension(120, 36));
        t2.setPreferredSize(new Dimension(120, 36));
        t1.addActionListener(e -> this.app.goPage("Deposit"));
        t2.addActionListener(e -> this.app.goPage("Withdraw"));
        tabs.add(t1);
        tabs.add(t2);
        p.add(tabs);
        p.add(Box.createVerticalStrut(30));
        this.moneyTitle.setAlignmentX(0.0F);
        this.moneyHint.setAlignmentX(0.0F);
        p.add(this.moneyTitle);
        p.add(this.moneyHint);
        p.add(Box.createVerticalStrut(20));
        addRow(p, "Amount (PHP)", this.moneyAmount);
        Widgets.RoundButton go = new Widgets.RoundButton("Confirm", true);
        go.setAlignmentX(0.0F);
        go.addActionListener(e -> this.doMoney());
        p.add(go);
        p.add(Box.createVerticalGlue());
        return p;
    }

    void refresh() {
        this.moneyHint.setText("Enter the amount you want to " + this.moneyMode.toLowerCase() + ".   Your balance: ₱ " + money(this.app.user.getBalance()));
    }

    void showMode(String mode) {
        this.moneyTitle.setText(mode + " Money");
        this.moneyAmount.setText("");
    }

    void doMoney() {
        Account user = this.app.user;
        if (this.moneyMode.equals("Withdraw") && user.getBalance() <= 1000.0) {
            this.popup
                    .error("You cannot withdraw anymore.\nYour account must keep at least ₱ " + money(1000.0) + ".\n\nYour balance: ₱ " + money(user.getBalance()));
        } else {
            double amount = readAmount(this.moneyAmount.getText());
            if (amount <= 0.0) {
                this.popup.error("Please enter a valid amount.");
            } else if (this.moneyMode.equals("Withdraw") && amount > user.getBalance() - 1000.0) {
                this.popup
                        .error("Insufficient balance.\nYou can withdraw up to ₱ " + money(user.getBalance() - 1000.0) + ".\nYour balance: ₱ " + money(user.getBalance()));
            } else if (this.app.askPin()) {
                String type = this.moneyMode.equals("Deposit") ? "Deposit" : "Withdrawal";
                String date = now();
                String ref = this.app.bank.newRef();

                label75: {
                    try {
                        if (this.moneyMode.equals("Deposit")) {
                            user.deposit(amount);
                        } else {
                            user.withdraw(amount);
                        }

                        this.app.bank.addHistory(user, ref, date, type, amount, this.moneyMode.equals("Deposit"));
                        break label75;
                    } catch (BankException var11) {
                        this.popup.error(var11.getMessage());
                    } finally {
                        this.moneyAmount.setText("");
                    }

                    return;
                }

                this.app.refreshAll();
                if (this.popup.askYesNo("Receipt", type + " successful!\n\nDo you want to print a receipt?")) {
                    JTextArea receipt = new JTextArea(
                            "        MALIPAY BANK\n Holy Cross of Davao College\n------------------------------\nRef No. : "
                                    + ref
                                    + "\nDate    : "
                                    + date
                                    + "\nType    : "
                                    + type
                                    + "\nAmount  : PHP "
                                    + money(amount)
                                    + "\nBalance : PHP "
                                    + money(user.getBalance())
                                    + "\nCard No.: **** **** "
                                    + user.getCard().substring(8)
                                    + "\n------------------------------\n   Thank you for banking!"
                    );
                    receipt.setFont(new Font("Monospaced", 0, 14));
                    receipt.setEditable(false);
                    receipt.setBackground(PANEL);
                    receipt.setForeground(TEXT);
                    receipt.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                    this.popup.popup("Receipt", GREEN, receipt, "Close", null);
                }
            }
        }
    }
}
