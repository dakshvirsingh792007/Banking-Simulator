import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

// stores all accounts
class Bank {
    private final HashMap<Integer, Account> accounts = new HashMap<>();
    private final HashSet<String> mobiles = new HashSet<>();
    private int nextAccountNumber = 1001;

    boolean isMobileUsed(String mobile) {
        return mobiles.contains(mobile);
    }
// HELLO 
    Account createAccount(boolean savings, String name, String mobile, String password, double opening) {
        Account acc;
        if (savings) {
            acc = new SavingsAccount(nextAccountNumber, name, mobile, password);
        } else {
            acc = new CurrentAccount(nextAccountNumber, name, mobile, password);
        }
        acc.deposit(opening);
        accounts.put(nextAccountNumber, acc);
        mobiles.add(mobile);
        nextAccountNumber++;
        return acc;
    }

    Account find(int number) {
        return accounts.get(number);
    }

    // null if wrong number or password
    Account login(int number, String password) {
        Account acc = accounts.get(number);
        if (acc != null && acc.checkPassword(password)) {
            return acc;
        }
        return null;
    }

    boolean transfer(Account from, Account to, double amount) {
        if (from == to || !from.canWithdraw(amount)) {
            return false;
        }
        from.debit(amount, "TRANSFER OUT", "To account " + to.getAccountNumber());
        to.credit(amount, "TRANSFER IN", "From account " + from.getAccountNumber());
        return true;
    }
}

public class Accounts {

    static final Scanner SC = new Scanner(System.in);
    static final Bank bank = new Bank();

    private static final double SAVINGS_OPENING = 500;
    private static final double CURRENT_OPENING = 1000;

    public static void main(String[] args) {
        System.out.println("=========== XYZ BANK - TRANSACTION SIMULATOR ===========");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Create new account");
            System.out.println("2. Sign in");
            System.out.println("3. Exit");
            int choice = readInt("Enter choice: ");

            if (choice == 1) {
                createAccount();
            } else if (choice == 2) {
                signIn();
            } else if (choice == 3) {
                running = false;
            } else {
                System.out.println("  ERROR: Please enter 1, 2 or 3.");
            }
        }
        System.out.println("Thank you for banking with XYZ Bank. Goodbye!");
    }

    // create account
    private static void createAccount() {
        System.out.println("--- Create new account (type CANCEL at any step to go back) ---");

        String name = readName();
        if (name == null) {
            return;
        }
        String mobile = readMobile();
        if (mobile == null) {
            return;
        }
        int type = readAccountType();
        if (type == 0) {
            return;
        }
        String password = readNewPassword(name);
        if (password == null) {
            return;
        }
        double minimum = (type == 1) ? SAVINGS_OPENING : CURRENT_OPENING;
        double opening = readOpeningDeposit(minimum);
        if (opening < 0) {
            return;
        }

        Account acc = bank.createAccount(type == 1, name, mobile, password, opening);
        System.out.println();
        System.out.println("Account created successfully!");
        System.out.println("Account number : " + acc.getAccountNumber() + "   (use this to sign in)");
        System.out.println("Account holder : " + acc.getHolderName());
        System.out.println("Account type   : " + acc.getAccountType());
        System.out.println("Rules          : " + acc.getRules());
        Reports.printReceipt(acc.getLastTransaction(), acc);
    }

    private static String readName() {
        while (true) {
            String s = readLine("Enter your full name: ").replaceAll("\\s+", " ");
            if (s.equalsIgnoreCase("CANCEL")) {
                return null;
            }
            String problem = nameProblem(s);
            if (problem == null) {
                return s;
            }
            System.out.println("  ERROR: " + problem);
        }
    }

    static String nameProblem(String s) {
        if (!s.matches("[A-Za-z]+( [A-Za-z]+)*")) return "Name can contain only letters and spaces.";
        if (s.length() < 2 || s.length() > 30) return "Name must be 2 to 30 characters long.";
        return null;
    }

    private static String readMobile() {
        while (true) {
            String s = readLine("Enter 10-digit mobile number: ");
            if (s.equalsIgnoreCase("CANCEL")) {
                return null;
            }
            String problem = mobileProblem(s);
            if (problem == null) {
                return s;
            }
            System.out.println("  ERROR: " + problem);
        }
    }

    static String mobileProblem(String s) {
        if (!s.matches("\\d{10}")) return "Mobile number must be exactly 10 digits (numbers only).";
        if (s.charAt(0) < '6') return "Mobile number must start with 6, 7, 8 or 9.";
        if (bank.isMobileUsed(s)) return "An account already exists with this mobile number.";
        return null;
    }

    static double minimumOpening(boolean savings) {
        return savings ? SAVINGS_OPENING : CURRENT_OPENING;
    }

    // 1 = savings, 2 = current, 0 = cancel
    private static int readAccountType() {
        while (true) {
            String s = readLine("Account type (1 = Savings, 2 = Current): ");
            if (s.equalsIgnoreCase("CANCEL")) {
                return 0;
            }
            if (s.equals("1") || s.equals("2")) {
                return Integer.parseInt(s);
            }
            System.out.println("  ERROR: Enter 1 for Savings or 2 for Current.");
        }
    }

    private static String readNewPassword(String name) {
        System.out.println("Password rules: 8-20 characters, no spaces, at least one uppercase letter,");
        System.out.println("                one lowercase letter, one digit and one special character (@#$%!...)");
        while (true) {
            String p = readLine("Set a password: ");
            if (p.equalsIgnoreCase("CANCEL")) {
                return null;
            }
            String problem = passwordProblem(p, name);
            if (problem != null) {
                System.out.println("  ERROR: " + problem);
                continue;
            }
            String again = readLine("Confirm password: ");
            if (again.equalsIgnoreCase("CANCEL")) {
                return null;
            }
            if (!p.equals(again)) {
                System.out.println("  ERROR: Passwords do not match. Try again.");
                continue;
            }
            return p;
        }
    }

    // returns null if password is ok
    static String passwordProblem(String p, String name) {
        if (p.length() < 8 || p.length() > 20) {
            return "Password must be 8 to 20 characters long.";
        }
        if (p.contains(" ")) {
            return "Password must not contain spaces.";
        }
        boolean upper = false, lower = false, digit = false, special = false;
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (Character.isUpperCase(c)) {
                upper = true;
            } else if (Character.isLowerCase(c)) {
                lower = true;
            } else if (Character.isDigit(c)) {
                digit = true;
            } else {
                special = true;
            }
        }
        if (!upper) {
            return "Password needs at least one uppercase letter.";
        }
        if (!lower) {
            return "Password needs at least one lowercase letter.";
        }
        if (!digit) {
            return "Password needs at least one digit.";
        }
        if (!special) {
            return "Password needs at least one special character (@#$%!...).";
        }
        String firstName = name.split(" ")[0].toLowerCase();
        if (firstName.length() >= 3 && p.toLowerCase().contains(firstName)) {
            return "Password must not contain your name.";
        }
        return null;
    }

    private static double readOpeningDeposit(double minimum) {
        while (true) {
            String s = readLine("Opening deposit (minimum " + minimum + "): ");
            if (s.equalsIgnoreCase("CANCEL")) {
                return -1;
            }
            double v = Transactions.parseAmount(s);
            if (v < 0) {
                continue;
            }
            if (v < minimum) {
                System.out.println("  ERROR: Opening deposit must be at least " + minimum + ".");
            } else {
                return v;
            }
        }
    }

    // sign in
    private static void signIn() {
        int number;
        while (true) {
            String text = readLine("Enter account number (CANCEL to go back): ");
            if (text.equalsIgnoreCase("CANCEL")) {
                return;
            }
            if (text.matches("\\d{1,9}")) {
                number = Integer.parseInt(text);
                break;
            }
            System.out.println("  ERROR: Account number must contain digits only.");
        }
        // 3 tries for password
        for (int attempt = 1; attempt <= 3; attempt++) {
            String password = readLine("Enter password: ");
            Account acc = bank.login(number, password);
            if (acc != null) {
                System.out.println("Welcome to XYZ Bank, " + acc.getHolderName() + "!");
                Transactions.accountMenu(acc);
                return;
            }
            System.out.println("  ERROR: Invalid account number or password. Attempts left: " + (3 - attempt));
        }
        System.out.println("Too many failed attempts. Returning to main menu.");
    }

    // input helpers
    static String readLine(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye!");
            System.exit(0);
        }
        return SC.nextLine().trim();
    }

    static int readInt(String prompt) {
        String s = readLine(prompt);
        if (!s.matches("\\d{1,9}")) {
            return -1;
        }
        return Integer.parseInt(s);
    }
}
