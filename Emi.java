import java.util.Locale;
import java.util.StringJoiner;

// Home loan EMI calculation
public class Emi {
    static String problem(double loan, double rate, int years) {
        if (!(loan >= 500000 && loan <= 50000000)) return "Loan amount must be between 5 lakh and 5 crore.";
        if (!(rate >= 5 && rate <= 20)) return "Interest rate must be between 5% and 20%.";
        if (years < 1 || years > 30) return "Tenure must be between 1 and 30 years.";
        return null;
    }

    static double monthly(double loan, double rate, int months) {
        double r = rate / 12 / 100;
        double f = Math.pow(1 + r, months);
        return loan * r * f / (f - 1);
    }

    // yearly = true gives one row per year, otherwise the first 60 months
    static String json(double loan, double rate, int years, boolean yearly) {
        int n = years * 12;
        double emi = monthly(loan, rate, n), total = emi * n;
        double balance = loan, paid = 0, principal = 0, interest = 0;
        StringJoiner rows = new StringJoiner(",", "[", "]");
        for (int i = 1; i <= n; i++) {
            double in = balance * rate / 1200;
            double pr = emi - in;
            balance = Math.max(0, balance - pr);
            paid += emi;
            principal += pr;
            interest += in;
            boolean row = yearly ? i % 12 == 0 : i <= 60;
            if (row) {
                String label = yearly ? "Year " + i / 12 : "Month " + i;
                rows.add(String.format(Locale.US,
                        "{\"label\":\"%s\",\"emi\":%.2f,\"principal\":%.2f,\"interest\":%.2f,\"balance\":%.2f}",
                        label, paid, principal, interest, balance));
                paid = principal = interest = 0;
            } else if (!yearly) {
                paid = principal = interest = 0;
            }
        }
        long share = Math.round((total - loan) / total * 100);
        return String.format(Locale.US,
                "{\"emi\":%.2f,\"months\":%d,\"principal\":%.2f,\"interest\":%.2f,\"total\":%.2f,\"interestPct\":%d,\"rows\":%s}",
                emi, n, loan, total - loan, total, share, rows);
    }
}
