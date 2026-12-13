import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class Bank {
    private ArrayList<Account> accounts = new ArrayList<>();
    private int nextAccountNo = 1000001;
    private int nextRef = 100001;

    public void addAccount(Account a) {
        this.accounts.add(a);
    }

    public int nextAccountNumber() {
        return this.nextAccountNo++;
    }

    public String newRef() {
        return "REF" + this.nextRef++;
    }

    public Account findUser(String username) {
        for (Account a : this.accounts) {
            if (a.getUsername().equals(username)) {
                return a;
            }
        }

        return null;
    }

    public Account findCard(String card) {
        for (Account a : this.accounts) {
            if (a.getCard().equals(card)) {
                return a;
            }
        }

        return null;
    }

    public boolean validBirthday(String text) {
        if (!text.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        } else {
            try {
                SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy");
                format.setLenient(false);
                Date date = format.parse(text);
                return date.before(new Date()) && date.after(format.parse("01/01/1900"));
            } catch (ParseException var4) {
                return false;
            }
        }
    }

    public void addHistory(Account a, String ref, String date, String type, double amount, boolean moneyIn) {
        this.addHistory(a, ref, date, type, amount, moneyIn, "");
    }

    public void addHistory(Account a, String ref, String date, String type, double amount, boolean moneyIn, String note) {
        String sign = moneyIn ? "+" : "-";
        a.getHistory().add(new String[]{ref, date, type, sign + "₱" + Theme.money(amount), "₱" + Theme.money(a.getBalance()), note});
    }
}
