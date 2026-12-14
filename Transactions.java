import java.util.ArrayList;

interface Transactable {
    boolean deposit(double amount);
    boolean withdraw(double amount);
    double getBalance();
}

abstract class Account implements Transactable {
    private final int accountNumber;
    private final String holderName;
    private final String mobile;
    private final String password;
    private double balance;
    private final ArrayList<Transaction> history = new ArrayList<>();

    Account(int accountNumber, String holderName, String mobile, String password) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.mobile = mobile;
        this.password = password;
    }

    abstract String getAccountType();
    abstract double getMinimumBalance();
    abstract String getRules();

    // overridden in SavingsAccount
    boolean canWithdraw(double amount) {
        return amount > 0 && (balance - amount) >= getMinimumBalance();
    }

    @Override
    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        credit(amount, "DEPOSIT", "Cash deposit");
        return true;
    }

    @Override
    public boolean withdraw(double amount) {
        if (!canWithdraw(amount)) {
            return false;
        }
        debit(amount, "WITHDRAW", "Cash withdrawal");
        return true;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    // balance only changes here
    void credit(double amount, String type, String note) {
        balance += amount;
        history.add(new Transaction(type, amount, balance, note));
    }

    void debit(double amount, String type, String note) {
        balance -= amount;
        history.add(new Transaction(type, amount, balance, note));
    }

    Transaction getLastTransaction() {
        return history.get(history.size() - 1);
    }

    boolean checkPassword(String input) {
        return password.equals(input);
    }

    int getAccountNumber() {
        return accountNumber;
    }

    String getHolderName() {
        return holderName;
    }

    String getMobile() {
        return mobile;
    }

    ArrayList<Transaction> getHistory() {
        return history;
    }

    @Override
    public String toString() {
        return getAccountType() + " Account " + accountNumber + " (" + holderName + ")";
    }
}

class SavingsAccount extends Account {
    private static final double MAX_PER_WITHDRAWAL = 25000;

    SavingsAccount(int number, String name, String mobile, String password) {
        super(number, name, mobile, password);
    }

    @Override
    String getAccountType() {
        return "Savings";
    }

    @Override
    double getMinimumBalance() {
        return 500;
    }

    @Override
    String getRules() {
        return "Minimum balance 500, maximum 25000 per withdrawal/transfer";
    }

    @Override
    boolean canWithdraw(double amount) {
        return amount <= MAX_PER_WITHDRAWAL && super.canWithdraw(amount);
    }
}

class CurrentAccount extends Account {

    CurrentAccount(int number, String name, String mobile, String password) {
        super(number, name, mobile, password);
    }

    @Override
    String getAccountType() {
        return "Current";
    }

    // overdraft upto 5000
    @Override
    double getMinimumBalance() {
        return -5000;
    }

    @Override
    String getRules() {
        return "Overdraft allowed up to 5000, no per-withdrawal limit";
    }
}

class Transactions {

    private static final double MAX_AMOUNT = 1000000;

    // menu after login
    static void accountMenu(Account acc) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("--- " + acc + " ---");
            System.out.println("1. Check balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Mini statement (last 5)");
            System.out.println("6. Full statement");
            System.out.println("0. Log out");
            int choice = Accounts.readInt("Enter choice: ");

            if (choice == 1) {
                System.out.printf("Current balance: %.2f%n", acc.getBalance());
            } else if (choice == 2) {
                deposit(acc);
            } else if (choice == 3) {
                withdraw(acc);
            } else if (choice == 4) {
                transfer(acc);
            } else if (choice == 5) {
                Reports.miniStatement(acc);
            } else if (choice == 6) {
                Reports.fullStatement(acc);
            } else if (choice == 0) {
                System.out.println("Logged out successfully.");
                loggedIn = false;
            } else {
                System.out.println("  ERROR: Please choose a number from the menu.");
            }
        }
    }

    private static void deposit(Account acc) {
        double amount = readAmount("Amount to deposit (CANCEL to go back): ");
        if (amount < 0) {
            return;
        }
        acc.deposit(amount);
        Reports.printReceipt(acc.getLastTransaction(), acc);
    }

    private static void withdraw(Account acc) {
        while (true) {
            double amount = readAmount("Amount to withdraw (CANCEL to go back): ");
            if (amount < 0) {
                return;
            }
            if (acc.withdraw(amount)) {
                Reports.printReceipt(acc.getLastTransaction(), acc);
                return;
            }
            System.out.println("  ERROR: Withdrawal not allowed. (" + acc.getRules() + ") Try another amount.");
        }
    }

    private static void transfer(Account acc) {
        Account receiver = null;
        while (receiver == null) {
            String text = Accounts.readLine("Enter receiver account number (CANCEL to go back): ");
            if (text.equalsIgnoreCase("CANCEL")) {
                return;
            }
            String problem = receiverProblem(acc, text);
            if (problem != null) {
                System.out.println("  ERROR: " + problem);
            } else {
                receiver = Accounts.bank.find(Integer.parseInt(text));
            }
        }
        while (true) {
            double amount = readAmount("Amount to transfer to " + receiver.getHolderName() + " (CANCEL to go back): ");
            if (amount < 0) {
                return;
            }
            if (Accounts.bank.transfer(acc, receiver, amount)) {
                Reports.printReceipt(acc.getLastTransaction(), acc);
                return;
            }
            System.out.println("  ERROR: Transfer not allowed. (" + acc.getRules() + ") Try another amount.");
        }
    }

    // returns -1 on cancel
    private static double readAmount(String prompt) {
        while (true) {
            String s = Accounts.readLine(prompt);
            if (s.equalsIgnoreCase("CANCEL")) {
                return -1;
            }
            double v = parseAmount(s);
            if (v >= 0) {
                return v;
            }
        }
    }

    // checks if amount is valid
    static double parseAmount(String s) {
        String problem = amountProblem(s);
        if (problem != null) {
            System.out.println("  ERROR: " + problem);
            return -1;
        }
        return Double.parseDouble(s);
    }

    static String amountProblem(String s) {
        double v;
        try {
            v = Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return "'" + s + "' is not a valid amount.";
        }
        if (Double.isNaN(v) || Double.isInfinite(v)) return "'" + s + "' is not a valid amount.";
        if (v <= 0) return "Amount must be greater than zero.";
        if (Math.abs(v * 100 - Math.round(v * 100)) > 1e-6) return "Amount can have at most 2 decimal places.";
        if (v > MAX_AMOUNT) return "Amount cannot exceed " + MAX_AMOUNT + " per transaction.";
        return null;
    }

    static String receiverProblem(Account from, String text) {
        if (!text.matches("\\d{1,9}")) return "Account number must contain digits only.";
        Account found = Accounts.bank.find(Integer.parseInt(text));
        if (found == null) return "Receiver account not found.";
        if (found == from) return "You cannot transfer to your own account.";
        return null;
    }
}
