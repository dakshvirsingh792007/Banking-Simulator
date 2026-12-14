import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.ListIterator;

class Transaction implements Comparable<Transaction> {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
    private static int counter = 0;

    private final int sequence;
    private final String id;
    private final LocalDateTime time;
    private final String type;
    private final double amount;
    private final double balanceAfter;
    private final String note;

    Transaction(String type, double amount, double balanceAfter, String note) {
        this.sequence = ++counter;
        this.id = String.format("TXN%06d", sequence);
        this.time = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.note = note;
    }

    String getId() {
        return id;
    }

    String getTime() {
        return time.format(FORMAT);
    }

    double getAmount() {
        return amount;
    }

    String getType() { return type; }
    double getBalanceAfter() { return balanceAfter; }
    String getNote() { return note; }

    // sort by order they were made
    @Override
    public int compareTo(Transaction other) {
        return Integer.compare(this.sequence, other.sequence);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %-12s | %10.2f | Bal: %10.2f | %s",
                id, getTime(), type, amount, balanceAfter, note);
    }
}

class Reports {

    static void printReceipt(Transaction t, Account acc) {
        System.out.println("------------- RECEIPT -------------");
        System.out.println("Transaction ID : " + t.getId());
        System.out.println("Date and time  : " + t.getTime());
        System.out.println(t);
        System.out.printf("Current balance: %.2f%n", acc.getBalance());
        System.out.println("-----------------------------------");
    }

    // 1 = oldest, 2 = latest, 3 = highest amount
    static void sortBy(ArrayList<Transaction> list, int sort) {
        Collections.sort(list);
        if (sort == 2) Collections.reverse(list);
        if (sort == 3) list.sort(Comparator.comparingDouble(Transaction::getAmount).reversed());
    }

    // last 5, newest first
    static void miniStatement(Account acc) {
        ArrayList<Transaction> history = acc.getHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("Last 5 transactions (latest first):");
        ListIterator<Transaction> it = history.listIterator(history.size());
        int shown = 0;
        while (it.hasPrevious() && shown < 5) {
            System.out.println(it.previous());
            shown++;
        }
    }

    static void fullStatement(Account acc) {
        ArrayList<Transaction> list = new ArrayList<>(acc.getHistory());
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("Sort by: 1 = Oldest first, 2 = Latest first, 3 = Highest amount first");
        int sort = Accounts.readInt("Enter choice: ");
        while (sort < 1 || sort > 3) {
            System.out.println("  ERROR: Please enter 1, 2 or 3.");
            sort = Accounts.readInt("Enter choice: ");
        }

        sortBy(list, sort);

        System.out.println("---------------- STATEMENT ----------------");
        Iterator<Transaction> it = list.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
        System.out.printf("Current balance: %.2f%n", acc.getBalance());
    }
}
