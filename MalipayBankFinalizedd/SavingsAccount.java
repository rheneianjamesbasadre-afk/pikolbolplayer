public class SavingsAccount extends Account {
    public SavingsAccount(String fullName, String username, String password, String pin, String email, String birthday, int accountNo, String card) {
        super(fullName, username, password, pin, email, birthday, accountNo, card);
    }

    @Override
    public double getMinBalance() {
        return 1000.0;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}
