package DemoATM;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ATMMain {

    private static Scanner sc = new Scanner(System.in);
    private static Map<String, Account> accounts = new HashMap<>();
    private static Account currentAccount = null;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== ATM SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Cardless Deposit");
            System.out.println("4. Exit");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1": createAccount(); break;
                case "2":
                    if (accounts.isEmpty()) {
                        System.out.println("No accounts found. Please create one first.");
                    } else if (login()) {
                        atmMenu();
                    }
                    break;
                case "3": cardlessDeposit(); break;
                case "4":
                    System.out.println("Thanks for using ATM.");
                    System.exit(0);

               
                default:
                    System.out.println("Invalid input, choose 1, 2, or 3.");
            }
        }
    }

    private static void createAccount() {
        String name;
        do {
            System.out.print("Enter Name: ");
            name = sc.nextLine();
            if (!ValidationUtil.isValidName(name)) {
                System.out.println("Invalid name. Alphabets only.");
            }
        } while (!ValidationUtil.isValidName(name));

        String accNo;
        while (true) {
            System.out.print("Enter Account Number (10-16 digits): ");
            accNo = sc.nextLine();
            if (!ValidationUtil.isDigitsOnly(accNo) || accNo.length() < 10 || accNo.length() > 16) {
                System.out.println("Account number must be 10-16 digits.");
            } else if (accounts.containsKey(accNo)) {
                System.out.println("Account already exists.");
            } else break;
        }

        String pin;
        do {
            System.out.print("Set 4-digit PIN: ");
            pin = sc.nextLine();
        } while (!ValidationUtil.isDigitsOnly(pin) || pin.length() != 4);

        String mobile;
        do {
            System.out.print("Enter mobile number (10 digits): ");
            mobile = sc.nextLine();
            if (!mobile.matches("\\d{10}")) {
                System.out.println("Invalid mobile number.");
            }
        } while (!mobile.matches("\\d{10}"));

        double balance;
        while (true) {
            try {
                System.out.print("Enter initial balance (multiple of 100): ");
                balance = Double.parseDouble(sc.nextLine());
                if (!ValidationUtil.isValidAmount(balance) || !ValidationUtil.isMultipleOf100(balance)) {
                    System.out.println("Amount must be >0 and multiple of 100.");
                } else break;
            } catch (Exception e) {
                System.out.println("Invalid input.");
            }
        }

        // Generate unique 16-digit card number
        String cardNumber;
        while (true) {
            String tempCard = "";
            for (int i = 0; i < 16; i++) {
                tempCard += (int) (Math.random() * 10);
            }
            final String finalCard = tempCard;
            boolean exists = accounts.values().stream()
                    .anyMatch(a -> a.getCardNumber().equals(finalCard));
            if (!exists) {
                cardNumber = finalCard;
                break;
            }
        }

        Account acc = new Account(name, accNo, pin, balance, mobile, cardNumber);
        acc.addTransaction(new Transaction("DEPOSIT  ", balance, balance));
        accounts.put(accNo, acc);

        System.out.println("Account created successfully.");
        System.out.println("Your 16-digit ATM Card Number is: " + cardNumber);
        System.out.println("Use this card number and your PIN to login.");
    }

    private static boolean login() {
        int attempts = 3;
        while (attempts-- > 0) {
            System.out.print("Enter Card Number: ");
            String card = sc.nextLine();
            System.out.print("Enter PIN: ");
            String pin = sc.nextLine();
  //lambda expression 
            Account aObj = accounts.values().stream()
                    .filter(a -> a.getCardNumber().equals(card))
                    .findFirst().orElse(null);

            if (aObj != null && aObj.getPin().equals(pin)) {
                currentAccount = aObj;
                System.out.println("Login successful.");
                return true;
            }
            System.out.println("Invalid card or PIN. Attempts left: " + attempts);
        }
        System.out.println("Returning to main menu.");
        return false;
    }

    private static void atmMenu() {
        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Balance");
            System.out.println("4. Mini Statement");
            System.out.println("5. Change PIN");
            System.out.println("6. Fast Cash");
            System.out.println("7. Change Mobile Number");
            System.out.println("8. Logout");
            System.out.print("Choose: ");

            String c = sc.nextLine();
            switch (c) {
                case "1": deposit(); break;
                case "2": withdraw(); break;
                case "3": System.out.println("Balance: " + currentAccount.getBalance()); break;
                case "4": miniStatement(); break;
                case "5": changePin(); break;
                case "6": fastCash(); break;
                case "7": changeMobileNumber(); break;
                case "8": currentAccount = null; return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void deposit() {
        System.out.print("Enter deposit amount: ");
        double amt = Double.parseDouble(sc.nextLine());
        if (!ValidationUtil.isValidAmount(amt) || !ValidationUtil.isMultipleOf50(amt)) {
            System.out.println("Amount must be >0 and multiple of 50.");
            return;
        }
        currentAccount.deposit(amt);
        System.out.println("Deposit successful.");
    }

    private static void withdraw() {
        System.out.print("Enter withdraw amount: ");
        double amt = Double.parseDouble(sc.nextLine());
        if (!ValidationUtil.isValidAmount(amt) || !ValidationUtil.isMultipleOf100(amt)) {
            System.out.println("Amount must be >0 and multiple of 100.");
            return;
        }
        if(amt>=10000) {
        	System.out.println("Amount exceeds limit");
        	return;
        }
        if (!currentAccount.withdraw(amt)) {
            System.out.println("Insufficient balance.");
        } else {
            System.out.println("Withdrawal successful.");
        }
    }

    private static void miniStatement() {
        if (currentAccount.getTransactions().isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            System.out.println("\n--- Mini Statement ---");
            System.out.println("\nDate & Time          | Type      | Amount     | Balance");
            System.out.println("-------------------------------------------------------------");
            for (Transaction t : currentAccount.getTransactions()) {
                System.out.println(t);
            }
        }
    }

    private static void changePin() {

        System.out.print("Enter registered mobile number: ");
        String mobile = sc.nextLine();

        if (!mobile.equals(currentAccount.getMobileNumber())) {
            System.out.println("Mobile number verification failed.");
            return;
        }

        int otp = (int) (Math.random() * 9000) + 1000;
        System.out.println("OTP (simulated): " + otp);

        System.out.print("Enter OTP: ");
        String otpInput = sc.nextLine();
        if (!otpInput.equals(String.valueOf(otp))) {
            System.out.println("Incorrect OTP.");
            return;
        }

        System.out.print("Enter current PIN: ");
        String oldPin = sc.nextLine();
        if (!oldPin.equals(currentAccount.getPin())) {
            System.out.println("Incorrect current PIN.");
            return;
        }

        System.out.print("Enter new 4-digit PIN: ");
        String newPin = sc.nextLine();

        if (!ValidationUtil.isDigitsOnly(newPin) || newPin.length() != 4) {
            System.out.println("PIN must be exactly 4 digits.");
            return;
        }

        if (newPin.equals(oldPin)) {
            System.out.println("New PIN cannot be same as old PIN.");
            return;
        }

        currentAccount.changePin(newPin);
        System.out.println("PIN changed successfully.");
    }

    private static void fastCash() {
        System.out.println("\n===== FAST CASH =====");
        System.out.println("1. 500");
        System.out.println("2. 1000");
        System.out.println("3. 2000");
        System.out.println("4. 5000");
        System.out.println("5. 10000");
        System.out.print("Choose option: ");

        String choice = sc.nextLine();
        double amount = 0;

        switch (choice) {
            case "1": amount = 500; break;
            case "2": amount = 1000; break;
            case "3": amount = 2000; break;
            case "4": amount = 5000; break;
            case "5": amount = 10000; break;
            default:
                System.out.println("Invalid fast cash option.");
                return;
        }

        if (amount > currentAccount.getBalance()) {
            System.out.println("Insufficient balance.");
            return;
        }

        currentAccount.withdraw(amount);
        System.out.println("Please collect your cash: " + amount);
    }
    private static void changeMobileNumber() {

        System.out.print("Enter current PIN: ");
        String pin = sc.nextLine();
        if (!pin.equals(currentAccount.getPin())) {
            System.out.println("Incorrect PIN.");
            return;
        }

        System.out.print("Enter registered mobile number: ");
        String oldMobile = sc.nextLine();
        if (!oldMobile.equals(currentAccount.getMobileNumber())) {
            System.out.println("Mobile number does not match records.");
            return;
        }

        String newMobile;
        do {
            System.out.print("Enter new mobile number: ");
            newMobile = sc.nextLine();
            if (!newMobile.matches("\\d{10}")) {
                System.out.println("Mobile number must be exactly 10 digits.");
            }
        } while (!newMobile.matches("\\d{10}"));

        currentAccount.setMobileNumber(newMobile);
        System.out.println("Mobile number updated successfully.");
    }
    
    
    //===== CARDLESS DEPOSIT =====
    private static void cardlessDeposit() {

        System.out.println("\n===== CARDLESS DEPOSIT =====");

        System.out.print("Enter Account Number: ");
        String accNo = sc.nextLine();

        Account acc = accounts.get(accNo);
        if (acc == null) {
            System.out.println("Account not found.");
            return;
        }

        System.out.print("Enter registered mobile number: ");
        String mobile = sc.nextLine();

        if (!mobile.equals(acc.getMobileNumber())) {
            System.out.println("Mobile number does not match.");
            return;
        }

        System.out.println("\nAccount Holder: " + acc.getName());
        System.out.println("Account Number: " + acc.getAccountNumber());

        System.out.print("Confirm deposit? (YES / NO): ");
        String confirm = sc.nextLine();

        if (!confirm.equalsIgnoreCase("YES")) {
            System.out.println("Transaction cancelled.");
            return;
        }

        double amount;
        try {
            System.out.print("Enter deposit amount: ");
            amount = Double.parseDouble(sc.nextLine());

            if (!ValidationUtil.isValidAmount(amount)
                    || !ValidationUtil.isMultipleOf100(amount)) {
                System.out.println("Amount must be greater than 0 and multiple of 100.");
                return;
            }

        } catch (Exception e) {
            System.out.println("Invalid amount.");
            return;
        }

        acc.deposit(amount);
        System.out.println("Deposit successful.");
        System.out.println("Amount credited: " + amount);
    }



}
