import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;

public class LoginScreen extends Theme {
    private MalipayBank app;
    private Popup popup;
    JTextField loginUser = makeField();
    JPasswordField loginPass = makePassField();
    JPasswordField loginPin = makePassField();
    int pinTries = 0;
    JLabel processLabel = makeLabel("", 20, true, TEXT);

    public LoginScreen(MalipayBank app) {
        this.app = app;
        this.popup = app.popup;
        pinOnly(this.loginPin);
    }

    void clearFields() {
        this.loginUser.setText("");
        this.loginPass.setText("");
    }

    JPanel makeLoginScreen() {
        JPanel screen = new JPanel(new GridLayout(1, 2));
        JPanel left = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setPaint(new GradientPaint(0.0F, 0.0F, Theme.BEIGE, 0.0F, this.getHeight(), Theme.SAGE));
                g2.fillRect(0, 0, this.getWidth(), this.getHeight());
                super.paintComponent(g);
            }
        };
        left.setOpaque(false);
        JPanel logo = makeLogo(110);
        JLabel tag = makeLabel("Masmasaligan pa kaysa saiya.", 14, false, TEXT);
        tag.setAlignmentX(0.5F);
        logo.add(Box.createVerticalStrut(8));
        logo.add(tag);
        left.add(logo);
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(BG);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, 1));
        form.setPreferredSize(new Dimension(300, 400));
        JLabel welcome = makeLabel("Welcome Back", 24, true, TEXT);
        welcome.setAlignmentX(0.0F);
        form.add(welcome);
        form.add(Box.createVerticalStrut(20));
        addRow(form, "Username", this.loginUser);
        addRow(form, "Password", passwordBox(this.loginPass));
        Widgets.RoundButton loginBtn = new Widgets.RoundButton("Login", true);
        loginBtn.addActionListener(e -> this.doLogin());
        this.loginPass.addActionListener(e -> this.doLogin());
        loginBtn.setAlignmentX(0.0F);
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(10));
        Widgets.RoundButton createBtn = new Widgets.RoundButton("Create an Account", false);
        createBtn.addActionListener(e -> this.app.screens.show(this.app.root, "register"));
        createBtn.setAlignmentX(0.0F);
        form.add(createBtn);
        form.add(Box.createVerticalStrut(12));
        JPanel links = new JPanel(new FlowLayout(1, 0, 0));
        links.setOpaque(false);
        JButton forgot = makeLink("Forgot PIN?");
        JButton help = makeLink("Help Center");
        forgot.addActionListener(e -> this.forgotPin());
        help.addActionListener(e -> this.helpCenter());
        links.add(forgot);
        links.add(makeLabel(" • ", 12, false, TEXT));
        links.add(help);
        links.setAlignmentX(0.0F);
        form.add(links);
        right.add(form);
        screen.add(left);
        screen.add(right);
        return screen;
    }

    JPanel makePinScreen() {
        JPanel screen = new JPanel(new GridBagLayout());
        screen.setBackground(BG);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, 1));
        form.setPreferredSize(new Dimension(300, 300));
        JLabel title = makeLabel("Enter PIN to Continue", 24, true, TEXT);
        title.setAlignmentX(0.0F);
        form.add(title);
        form.add(Box.createVerticalStrut(20));
        addRow(form, "PIN (6 digits)", passwordBox(this.loginPin));
        Widgets.RoundButton go = new Widgets.RoundButton("Continue", true);
        go.setAlignmentX(0.0F);
        go.addActionListener(e -> this.doPin());
        this.loginPin.addActionListener(e -> this.doPin());
        form.add(go);
        form.add(Box.createVerticalStrut(10));
        Widgets.RoundButton cancel = new Widgets.RoundButton("Cancel", false);
        cancel.setAlignmentX(0.0F);
        cancel.addActionListener(e -> {
            this.app.user = null;
            this.app.screens.show(this.app.root, "login");
        });
        form.add(cancel);
        screen.add(form);
        return screen;
    }

    JPanel makeProcessScreen() {
        JPanel screen = new JPanel(new GridBagLayout());
        screen.setBackground(BG);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, 1));
        JPanel logo = makeLogo(80);
        logo.setAlignmentX(0.5F);
        this.processLabel.setAlignmentX(0.5F);
        p.add(logo);
        p.add(Box.createVerticalStrut(25));
        p.add(this.processLabel);
        screen.add(p);
        return screen;
    }

    void doLogin() {
        Account a = this.app.bank.findUser(this.loginUser.getText().trim());
        if (a != null && a.checkPassword(new String(this.loginPass.getPassword()))) {
            this.app.user = a;
            this.pinTries = 0;
            this.loginPin.setText("");
            this.app.screens.show(this.app.root, "pin");
        } else {
            this.popup.error("Wrong username or password.");
        }
    }

    void doPin() {
        if (!this.app.user.checkPin(new String(this.loginPin.getPassword()))) {
            this.pinTries++;
            this.loginPin.setText("");
            if (this.pinTries >= 3) {
                this.popup.error("Too many wrong tries.\nThe program will now close.");
                System.exit(0);
            } else {
                this.popup.error("Wrong PIN. Tries left: " + (3 - this.pinTries));
            }
        } else {
            this.processLabel.setText("Processing your card... Please wait");
            this.app.screens.show(this.app.root, "process");
            Timer wait = new Timer(5000, e -> {
                this.processLabel.setText("Welcome, " + this.app.user.getFullName() + "!");
                Timer welcome = new Timer(1500, e2 -> {
                    this.app.goPage("Dashboard");
                    this.app.screens.show(this.app.root, "app");
                });
                welcome.setRepeats(false);
                welcome.start();
            });
            wait.setRepeats(false);
            wait.start();
        }
    }

    void forgotPin() {
        JTextField email = makeField();
        JTextField username = makeField();
        JPanel body = makeColumn();
        addRow(body, "Registered email address", email);
        addRow(body, "Username", username);
        if (this.popup.popup("Forgot PIN", SAGE, body, "Verify", "Cancel")) {
            Account a = this.app.bank.findUser(username.getText().trim());
            if (a != null && a.getEmail().equalsIgnoreCase(email.getText().trim())) {
                JPasswordField newPin = makePassField();
                pinOnly(newPin);
                JPanel body2 = makeColumn();
                addRow(body2, "Account verified. Enter your new 6-digit PIN", passwordBox(newPin));
                if (this.popup.popup("New PIN", SAGE, body2, "Save", "Cancel")) {
                    String pin = new String(newPin.getPassword());
                    if (pin.matches("\\d{6}")) {
                        a.setPin(pin);
                        this.popup.showInfo("PIN Changed", "Your PIN was changed.");
                    } else {
                        this.popup.error("PIN must be exactly 6 digits (numbers only).");
                    }
                }
            } else {
                this.popup.error("Account information does not match.");
            }
        }
    }

    void helpCenter() {
        JTextArea concern = new JTextArea(5, 25);
        concern.setBackground(FIELD);
        concern.setForeground(TEXT);
        concern.setFont(new Font("SansSerif", 0, 14));
        concern.setLineWrap(true);
        concern.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(concern);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(205, 196, 180)));
        JPanel body = makeColumn();
        JLabel label = makeLabel("Please enter your concern", 12, false, GRAY);
        label.setAlignmentX(0.0F);
        scroll.setAlignmentX(0.0F);
        body.add(label);
        body.add(Box.createVerticalStrut(3));
        body.add(scroll);
        if (this.popup.popup("Help Center", SAGE, body, "Submit", "Cancel") && !concern.getText().trim().isEmpty()) {
            this.popup.showInfo("Help Center", "Thank you! Your concern was submitted.");
        }
    }
}
