import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ProfilePage extends Theme {
    private MalipayBank app;
    private Popup popup;
    JLabel profName = makeLabel("", 22, true, TEXT);
    JLabel profUser = makeLabel("", 14, false, GRAY);
    JLabel profAcc = makeLabel("", 14, false, TEXT);
    JLabel profCard = makeLabel("", 14, false, TEXT);
    JLabel profBirthday = makeLabel("", 14, false, TEXT);
    JLabel profEmail = makeLabel("", 14, false, TEXT);

    public ProfilePage(MalipayBank app) {
        this.app = app;
        this.popup = app.popup;
    }

    JPanel makeProfile() {
        JPanel p = page();
        p.add(makeLabel("My Profile", 24, true, TEXT));
        p.add(Box.createVerticalStrut(20));
        this.profName.setAlignmentX(0.0F);
        this.profUser.setAlignmentX(0.0F);
        p.add(this.profName);
        p.add(this.profUser);
        p.add(Box.createVerticalStrut(20));
        Widgets.RoundBox info = new Widgets.RoundBox(new GridLayout(4, 1, 0, 10));
        info.setAlignmentX(0.0F);
        info.setMaximumSize(new Dimension(520, 170));
        info.add(this.profAcc);
        info.add(this.profCard);
        info.add(this.profBirthday);
        info.add(this.profEmail);
        p.add(info);
        p.add(Box.createVerticalStrut(20));
        Widgets.RoundButton edit = new Widgets.RoundButton("Edit Profile", true);
        edit.addActionListener(e -> this.editProfile());
        // ADDED: Change Password and Change PIN beside Edit Profile
        Widgets.RoundButton changePass = new Widgets.RoundButton("Change Password", false);
        changePass.addActionListener(e -> this.changeSecurity(false));
        Widgets.RoundButton changePin = new Widgets.RoundButton("Change PIN", false);
        changePin.addActionListener(e -> this.changeSecurity(true));
        JPanel menu = new JPanel(new GridLayout(1, 3, 12, 0));
        menu.setOpaque(false);
        menu.setAlignmentX(0.0F);
        menu.setMaximumSize(new Dimension(600, 42));
        menu.add(edit);
        menu.add(changePass);
        menu.add(changePin);
        p.add(menu);
        p.add(Box.createVerticalGlue());
        return p;
    }

    void refresh() {
        Account user = this.app.user;
        this.profName.setText(user.getFullName());
        this.profUser.setText(user.getUsername());
        this.profAcc.setText("Account Number :  " + user.getAccountNo());
        this.profCard.setText("ATM Card Number :  " + user.getCard());
        this.profBirthday.setText("Birthday :  " + user.getBirthday());
        this.profEmail.setText("Email Address :  " + user.getEmail());
    }

    void editProfile() {
        Account user = this.app.user;
        // ADDED: separate name boxes and birthday
        JTextField firstBox = makeField();
        JTextField lastBox = makeField();
        JTextField middleBox = makeField();
        JComboBox<String> suffixBox = DatePicker.makeSuffixBox();
        JTextField birthdayBox = makeField();
        JTextField userBox = makeField();
        JTextField emailBox = makeField();
        firstBox.setText(user.getFirstName());
        lastBox.setText(user.getLastName());
        middleBox.setText(user.getMiddleInitial());
        if (!user.getSuffix().isEmpty()) {
            suffixBox.setSelectedItem(user.getSuffix());
        }
        birthdayBox.setText(user.getBirthday());
        userBox.setText(user.getUsername());
        emailBox.setText(user.getEmail());
        JPanel body = makeColumn();
        addRow(body, "First Name", firstBox);
        addRow(body, "Last Name", lastBox);
        addRow(body, "Middle Initial / Suffix (optional)", DatePicker.sideBySide(middleBox, suffixBox));
        addRow(body, "Username", userBox);
        addRow(body, "Email Address", emailBox);
        addRow(body, "Birthday (click to pick)", DatePicker.makeDateBox(birthdayBox));
        if (this.popup.popup("Edit Profile", SAGE, body, "Save", "Cancel")) {
            String first = firstBox.getText().trim();
            String last = lastBox.getText().trim();
            String middle = middleBox.getText().trim().replace(".", "");
            String birthday = birthdayBox.getText();
            String username = userBox.getText().trim();
            String email = emailBox.getText().trim();
            Account other = this.app.bank.findUser(username);
            if (first.isEmpty() || last.isEmpty() || username.isEmpty() || email.isEmpty()) {
                this.popup.error("Please fill in all the boxes.");
            } else if (!middle.matches("\\p{L}?")) {
                this.popup.error("Middle initial must be one letter only.");
            } else if (!this.app.bank.validBirthday(birthday)) {
                this.popup.error("Please pick a valid birthday from the calendar.");
            } else if (!email.contains("@") || !email.contains(".")) {
                this.popup.error("Please enter a valid email address.");
            } else if (other != null && other != user) {
                this.popup.error("That username is already taken.");
            } else {
                user.setName(first, middle, last, DatePicker.getSuffix(suffixBox));
                user.setBirthday(birthday);
                user.setUsername(username);
                user.setEmail(email);
                this.app.refreshAll();
                this.popup.showInfo("Profile Updated", "Your changes were saved.");
            }
        }
    }

    // ADDED: asks username, email and old password before changing password or PIN
    void changeSecurity(boolean isPin) {
        Account user = this.app.user;
        String what = isPin ? "PIN" : "Password";
        JTextField userBox = makeField();
        JTextField emailBox = makeField();
        JPasswordField oldBox = makePassField();
        JPasswordField newBox = makePassField();
        JPasswordField confirmBox = makePassField();
        if (isPin) {
            pinOnly(newBox);
            pinOnly(confirmBox);
        }

        JPanel body = makeColumn();
        addRow(body, "Username", userBox);
        addRow(body, "Email Address", emailBox);
        addRow(body, "Old Password", passwordBox(oldBox));
        addRow(body, "New " + what, passwordBox(newBox));
        addRow(body, "Confirm New " + what, passwordBox(confirmBox));
        if (this.popup.popup("Change " + what, SAGE, body, "Save", "Cancel")) {
            String value = new String(newBox.getPassword());
            if (!userBox.getText().trim().equals(user.getUsername())
                    || !emailBox.getText().trim().equalsIgnoreCase(user.getEmail())
                    || !user.checkPassword(new String(oldBox.getPassword()))) {
                this.popup.error("Account information does not match.");
            } else if (value.isEmpty()) {
                this.popup.error("Please enter your new " + what + ".");
            } else if (isPin && !value.matches("\\d{6}")) {
                this.popup.error("PIN must be exactly 6 digits (numbers only).");
            } else if (!isPin && (value.length() < 8 || value.length() > 20)) { // ADDED
                this.popup.error("Password must be 8 to 20 characters.");
            } else if (!value.equals(new String(confirmBox.getPassword()))) {
                this.popup.error("The new " + what + " entries do not match.");
            } else {
                if (isPin) {
                    user.setPin(value);
                } else {
                    user.setPassword(value);
                }
                this.popup.showInfo(what + " Changed", "Your " + what + " was changed.");
            }
        }
    }
}
