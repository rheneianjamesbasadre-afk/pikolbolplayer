import java.util.ArrayList;

public abstract class Account {
    private String fullName;
    private String username;
    private String password;
    private String pin;
    private String email;
    private String card;
    private String birthday;
    private int accountNo;
    private double balance = 0.0;
    private ArrayList<String[]> history = new ArrayList<>();

    public Account(String fullName, String username, String password, String pin, String email, String birthday, int accountNo, String card) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.pin = pin;
        this.email = email;
        this.birthday = birthday;
        this.accountNo = accountNo;
        this.card = card;
    }

    // ADDED: separate name parts
    private String firstName = "";
    private String middleInitial = "";
    private String lastName = "";
    private String suffix = "";

    public abstract double getMinBalance();

    public abstract String getAccountType();

    public String getFullName() {
        return this.fullName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getEmail() {
        return this.email;
    }

    public String getBirthday() {
        return this.birthday;
    }

    public String getCard() {
        return this.card;
    }

    public int getAccountNo() {
        return this.accountNo;
    }

    public double getBalance() {
        return this.balance;
    }

    public ArrayList<String[]> getHistory() {
        return this.history;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    // ADDED: saves the name parts and rebuilds the full name
    public void setName(String first, String middle, String last, String suffix) {
        this.firstName = first;
        this.middleInitial = middle.toUpperCase();
        this.lastName = last;
        this.suffix = suffix;
        String name = first;
        if (!middle.isEmpty()) {
            name += " " + this.middleInitial + ".";
        }
        name += " " + last;
        if (!suffix.isEmpty()) {
            name += " " + suffix;
        }
        this.fullName = name;
    }

    // ADDED
    public String getFirstName() {
        return this.firstName;
    }

    public String getMiddleInitial() {
        return this.middleInitial;
    }

    public String getLastName() {
        return this.lastName;
    }

    public String getSuffix() {
        return this.suffix;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String text) {
        return this.password.equals(text);
    }

    public boolean checkPin(String text) {
        return this.pin.equals(text);
    }

    public void deposit(double amount) throws BankException {
        if (amount <= 0.0) {
            throw new BankException("Please enter a valid amount.");
        } else {
            this.balance += amount;
        }
    }

    public void withdraw(double amount) throws BankException {
        if (amount <= 0.0) {
            throw new BankException("Please enter a valid amount.");
        } else if (amount > this.balance - this.getMinBalance()) {
            throw new BankException("Insufficient balance. The account must keep the minimum balance.");
        } else {
            this.balance -= amount;
        }
    }

    public void sendOut(double amount) throws BankException {
        if (amount <= 0.0) {
            throw new BankException("Please enter a valid amount.");
        } else if (amount > this.balance) {
            throw new BankException("Insufficient balance.");
        } else {
            this.balance -= amount;
        }
    }
}
