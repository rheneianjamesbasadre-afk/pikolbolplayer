import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MalipayBank extends JFrame {
    Bank bank = new Bank();
    Popup popup = new Popup(this);
    Account user = null;
    CardLayout screens = new CardLayout();
    JPanel root = new JPanel(this.screens);
    CardLayout pages = new CardLayout();
    JPanel content = new JPanel(this.pages);
    JButton[] navButtons = new JButton[7];
    String[] navNames = new String[]{"Dashboard", "Transfer", "Deposit", "Withdraw", "History", "Profile", "Logout"};
    LoginScreen login;
    RegisterScreen register;
    DashboardPage dashboard;
    TransferPage transfer;
    MoneyPage money;
    HistoryPage history;
    ProfilePage profile;

    public MalipayBank() {
        this.setTitle("MALIPAY BANK");
        this.setDefaultCloseOperation(3);
        this.login = new LoginScreen(this);
        this.register = new RegisterScreen(this);
        this.dashboard = new DashboardPage(this);
        this.transfer = new TransferPage(this);
        this.money = new MoneyPage(this);
        this.history = new HistoryPage(this);
        this.profile = new ProfilePage(this);
        this.root.add(this.login.makeLoginScreen(), "login");
        this.root.add(this.register.makeRegisterScreen(), "register");
        this.root.add(this.login.makePinScreen(), "pin");
        this.root.add(this.login.makeProcessScreen(), "process");
        this.root.add(this.makeAppScreen(), "app");
        this.add(this.root);
        this.setSize(980, 680);
        this.setResizable(false);
        this.setLocationRelativeTo(null);
        this.screens.show(this.root, "login");
    }

    JPanel makeAppScreen() {
        JPanel app = new JPanel(new BorderLayout());
        app.setBackground(Theme.BG);
        JPanel side = new JPanel();
        side.setBackground(Theme.BEIGE);
        side.setLayout(new BoxLayout(side, 1));
        side.setPreferredSize(new Dimension(180, 0));
        side.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
        JPanel logo = Theme.makeLogo(48);
        logo.setAlignmentX(0.5F);
        side.add(logo);
        side.add(Box.createVerticalStrut(20));

        for (int i = 0; i < this.navNames.length; i++) {
            if (i == 6) {
                side.add(Box.createVerticalGlue());
            }

            String name = this.navNames[i];
            JButton b = new JButton(name);
            b.setFont(new Font("SansSerif", 0, 14));
            b.setForeground(Theme.TEXT);
            b.setHorizontalAlignment(2);
            b.setBackground(Theme.BEIGE);
            b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 8));
            b.setFocusPainted(false);
            b.setContentAreaFilled(false);
            b.setOpaque(true);
            b.setCursor(new Cursor(12));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            b.setAlignmentX(0.5F);
            b.addActionListener(e -> this.goPage(name));
            this.navButtons[i] = b;
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }

        app.add(side, "West");
        this.content.setBackground(Theme.BG);
        this.content.add(this.dashboard.makeDashboard(), "Dashboard");
        this.content.add(this.transfer.makeTransfer(), "Transfer");
        this.content.add(this.money.makeMoney(), "Money");
        this.content.add(this.history.makeHistory(), "History");
        this.content.add(this.profile.makeProfile(), "Profile");
        app.add(this.content, "Center");
        return app;
    }

    void goPage(String name) {
        if (name.equals("Logout")) {
            if (this.popup.askYesNo("Log Out", "Are you sure you want to log out?")) {
                this.user = null;
                this.login.clearFields();
                this.screens.show(this.root, "login");
                this.popup.showInfo("Logged Out", "You have been logged out.\nThank you for using MALIPAY BANK!");
            }
        } else {
            if (name.equals("Deposit") || name.equals("Withdraw")) {
                this.money.moneyMode = name;
            }

            this.refreshAll();
            if (!name.equals("Deposit") && !name.equals("Withdraw")) {
                this.pages.show(this.content, name);
            } else {
                this.money.showMode(name);
                this.pages.show(this.content, "Money");
            }

            for (int i = 0; i < this.navNames.length; i++) {
                boolean on = this.navNames[i].equals(name);
                this.navButtons[i].setBackground(on ? Theme.SAGE : Theme.BEIGE);
                this.navButtons[i].setForeground(Theme.TEXT);
            }
        }
    }

    void refreshAll() {
        if (this.user != null) {
            this.dashboard.refresh();
            this.transfer.refresh();
            this.money.refresh();
            this.history.refresh();
            this.profile.refresh();
        }
    }

    boolean askPin() {
        for (int tries = 3; tries > 0; tries--) {
            JPasswordField pin = Theme.makePassField();
            Theme.pinOnly(pin);
            JPanel body = Theme.makeColumn();
            Theme.addRow(body, "Enter your 6-digit PIN", Theme.passwordBox(pin));
            if (!this.popup.popup("PIN Authentication", Theme.SAGE, body, "Confirm", "Cancel")) {
                return false;
            }

            if (this.user.checkPin(new String(pin.getPassword()))) {
                return true;
            }

            if (tries > 1) {
                this.popup.error("Wrong PIN. Tries left: " + (tries - 1));
            }
        }

        this.popup.error("Too many wrong tries.\nThe program will now close.");
        System.exit(0);
        return false;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception var2) {
        }

        SwingUtilities.invokeLater(() -> new MalipayBank().setVisible(true));
    }
}
