import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TransferPage extends Theme {
    private MalipayBank app;
    private Popup popup;
    JLabel transferFrom = makeLabel("", 14, true, TEXT);
    JTextField transferTo = makeField();
    JTextField transferAcc = makeField();
    JTextField transferAmount = makeField();
    JTextField transferNote = makeField();

    public TransferPage(MalipayBank app) {
        this.app = app;
        this.popup = app.popup;
    }

    JPanel makeTransfer() {
        JPanel p = page();
        p.add(makeLabel("Money Transfer", 24, true, TEXT));
        p.add(makeLabel("Send money to another MALIPAY user", 13, false, GRAY));
        p.add(Box.createVerticalStrut(18));
        Widgets.RoundBox from = new Widgets.RoundBox(new BorderLayout());
        from.setAlignmentX(0.0F);
        from.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        from.add(makeLabel("Sender", 12, false, GREEN), "North");
        from.add(this.transferFrom, "Center");
        p.add(from);
        p.add(Box.createVerticalStrut(16));
        addRow(p, "Recipient's username", this.transferTo);
        addRow(p, "Recipient's account number", this.transferAcc);
        addRow(p, "Amount", this.transferAmount);
        addRow(p, "Note (optional)", this.transferNote);
        Widgets.RoundButton send = new Widgets.RoundButton("Send Money", true);
        send.setAlignmentX(0.0F);
        send.addActionListener(e -> this.doTransfer());
        p.add(send);
        p.add(Box.createVerticalGlue());
        return p;
    }

    void refresh() {
        this.transferFrom.setText(this.app.user.getFullName() + "  -  ₱ " + money(this.app.user.getBalance()));
    }

    void doTransfer() {
        Account user = this.app.user;
        Account to = this.app.bank.findUser(this.transferTo.getText().trim());
        double amount = readAmount(this.transferAmount.getText());
        String accText = this.transferAcc.getText().trim();
        if (to == null) {
            this.popup.error("Receiver not found.");
        } else if (!accText.equals(String.valueOf(to.getAccountNo()))) {
            this.popup.error("The account number does not match the receiver's username.");
        } else if (to == user) {
            this.popup.error("You cannot send money to yourself.");
        } else if (amount <= 0.0) {
            this.popup.error("Please enter a valid amount.");
        } else if (amount > user.getBalance()) {
            this.popup.error("Insufficient balance.\nYour balance is ₱ " + money(user.getBalance()));
        } else if (this.app.askPin()) {
            try {
                user.sendOut(amount);
                to.deposit(amount);
            } catch (BankException var9) {
                this.popup.error(var9.getMessage());
                return;
            }

            String date = now();
            String ref = this.app.bank.newRef();
            String note = this.transferNote.getText().trim();
            this.app.bank.addHistory(user, ref, date, "Transfer to " + to.getAccountNo(), amount, false, note);
            this.app.bank.addHistory(to, ref, date, "Transfer from " + user.getAccountNo(), amount, true, note);
            this.app.refreshAll();
            this.transferTo.setText("");
            this.transferAcc.setText("");
            this.transferAmount.setText("");
            this.transferNote.setText("");
            this.popup.showInfo("Transfer Successful", "Sent ₱ " + money(amount) + " to " + to.getFullName() + ".\nRef No.: " + ref);
        }
    }
}
