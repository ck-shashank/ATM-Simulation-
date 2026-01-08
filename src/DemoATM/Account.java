package DemoATM;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private String name;
    private String accountNumber; // internal ID
    private String pin;
    private double balance;
    private String mobileNumber;
    private String cardNumber; // 16-digit card number
    private List<Transaction> transactions;

    public Account(String name, String accountNumber, String pin,
                   double balance, String mobileNumber, String cardNumber) {
        this.name = name;
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
        this.mobileNumber = mobileNumber;
        this.cardNumber = cardNumber;
        this.transactions = new ArrayList<>();
    }

    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Transaction("DEPOSIT  ", amount, balance));
    }

    public boolean withdraw(double amount) {
        if (amount > balance) return false;
        balance -= amount;
        transactions.add(new Transaction("WITHDRAW ", amount, balance));
        return true;
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public void changePin(String newPin) {
        this.pin = newPin;
    }

    public String getPin() {
        return pin;
    }

    public double getBalance() {
        return balance;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }
    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }
    public String getName() {
        return name;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
   
}
