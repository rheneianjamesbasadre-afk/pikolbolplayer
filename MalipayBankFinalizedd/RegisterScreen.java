import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class RegisterScreen extends Theme {
    private MalipayBank app;
    private Popup popup;
    // ADDED: separate name boxes
    JTextField regFirst = makeField();
    JTextField regLast = makeField();
    JTextField regMiddle = makeField();
    JComboBox<String> regSuffix = DatePicker.makeSuffixBox();
    JTextField regUser = makeField();
    JTextField regEmail = makeField();
    JTextField regBirthday = makeField();
    JPasswordField regPass = makePassField();
    JPasswordField regPass2 = makePassField();
    JPasswordField regPin = makePassField();
    JPasswordField regPin2 = makePassField();

    public RegisterScreen(MalipayBank app) {
        this.app = app;
        this.popup = app.popup;
        pinOnly(this.regPin);
        pinOnly(this.regPin2);
    }

    JPanel makeRegisterScreen() {
        JPanel screen = new JPanel(new GridBagLayout());
        screen.setBackground(BG);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, 1));
        form.setPreferredSize(new Dimension(660, 500));
        JButton back = makeLink("← Back to Login");
        back.setAlignmentX(0.0F);
        back.addActionListener(e -> this.app.screens.show(this.app.root, "login"));
        form.add(back);
        form.add(Box.createVerticalStrut(5));
        JLabel title = makeLabel("Create Your Account", 22, true, TEXT);
        title.setAlignmentX(0.0F);
        form.add(title);
        form.add(Box.createVerticalStrut(14));
        JPanel columns = new JPanel(new GridLayout(1, 2, 30, 0));
        columns.setOpaque(false);
        columns.setAlignmentX(0.0F);
        columns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        JPanel leftColumn = makeColumn();
        JPanel rightColumn = makeColumn();
        // ADDED: name parts and calendar birthday
        addRow(leftColumn, "First Name", this.regFirst);
        addRow(leftColumn, "Last Name", this.regLast);
        addRow(leftColumn, "Middle Initial / Suffix (optional)", DatePicker.sideBySide(this.regMiddle, this.regSuffix));
        addRow(leftColumn, "Birthday (click to pick)", DatePicker.makeDateBox(this.regBirthday));
        addRow(leftColumn, "Email Address", this.regEmail);
        addRow(rightColumn, "Username", this.regUser);
        addRow(rightColumn, "Password", passwordBox(this.regPass));
        addRow(rightColumn, "Confirm Password", passwordBox(this.regPass2));
        addRow(rightColumn, "PIN (6 digits)", passwordBox(this.regPin));
        addRow(rightColumn, "Confirm PIN", passwordBox(this.regPin2));
        columns.add(leftColumn);
        columns.add(rightColumn);
        form.add(columns);
        form.add(Box.createVerticalStrut(6));
        Widgets.RoundButton reg = new Widgets.RoundButton("Register", true);
        reg.setAlignmentX(0.0F);
        reg.addActionListener(e -> this.doRegister());
        form.add(reg);
        screen.add(form);
        return screen;
    }

    void doRegister() {
        // ADDED
        String first = this.regFirst.getText().trim();
        String last = this.regLast.getText().trim();
        String middle = this.regMiddle.getText().trim().replace(".", "");
        String suffix = DatePicker.getSuffix(this.regSuffix);
        String username = this.regUser.getText().trim();
        String password = new String(this.regPass.getPassword());
        String password2 = new String(this.regPass2.getPassword());
        String pin = new String(this.regPin.getPassword());
        String pin2 = new String(this.regPin2.getPassword());
        String birthday = this.regBirthday.getText().trim();
        String email = this.regEmail.getText().trim();
        if (first.isEmpty() || last.isEmpty() || username.isEmpty() || password.isEmpty() || birthday.isEmpty() || email.isEmpty()) {
            this.popup.error("Please fill in all the boxes.");
        } else if (!middle.matches("\\p{L}?")) {
            this.popup.error("Middle initial must be one letter only.");
        } else if (password.length() < 8 || password.length() > 20) { // ADDED
            this.popup.error("Password must be 8 to 20 characters.");
        } else if (!password.equals(password2)) {
            this.popup.error("Passwords do not match. Please check them.");
        } else if (!pin.matches("\\d{6}")) {
            this.popup.error("PIN must be exactly 6 digits (numbers only).");
        } else if (!pin.equals(pin2)) {
            this.popup.error("PINs do not match. Please check them.");
        } else if (!this.app.bank.validBirthday(birthday)) {
            this.popup.error("Please pick a valid birthday from the calendar.");
        } else if (!email.contains("@") || !email.contains(".")) {
            this.popup.error("Please enter a valid email address.");
        } else if (this.app.bank.findUser(username) != null) {
            this.popup.error("That username is already taken.");
        } else {
            String card;
            do {
                card = String.valueOf(100000000000L + (long)(Math.random() * 9.0E11));
            } while (this.app.bank.findCard(card) != null);

            Account a = new SavingsAccount("", username, password, pin, email, birthday, this.app.bank.nextAccountNumber(), card);
            a.setName(first, middle, last, suffix); // ADDED
            this.app.bank.addAccount(a);
            this.popup
                    .showInfo(
                            "Account Created",
                            "Name: " + a.getFullName() + "\nAccount No.: " + a.getAccountNo() + "\nPIN: " + pin + "\n\nYou will use your PIN to log in.\nPlease remember them."
                    );
            this.regFirst.setText("");
            this.regLast.setText("");
            this.regMiddle.setText("");
            this.regSuffix.setSelectedIndex(0);
            this.regUser.setText("");
            this.regPass.setText("");
            this.regPass2.setText("");
            this.regPin.setText("");
            this.regPin2.setText("");
            this.regBirthday.setText("");
            this.regEmail.setText("");
            this.app.screens.show(this.app.root, "login");
        }
    }
}
