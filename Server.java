import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

// REST API over the existing Bank classes. Run: java Server
public class Server {
    // default executor handles one request at a time, so plain maps are safe
    private static final Map<String, Account> sessions = new HashMap<>();
    private static final Map<Integer, Integer> failures = new HashMap<>();

    private static final String API_KEY = System.getenv().getOrDefault("EMI_API_KEY", "demo-emi-key");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);
        server.createContext("/", Server::handle);
        server.start();
        System.out.println("XYZ Bank running at http://localhost:8080");
    }

    private static void handle(HttpExchange x) throws IOException {
        try {
            String path = x.getRequestURI().getPath();
            if (path.equals("/")) {
                String html = new String(Files.readAllBytes(Paths.get("index.html")), "UTF-8");
                send(x, 200, "text/html", html.replace("__API_KEY__", API_KEY).getBytes("UTF-8"));
                return;
            }
            Map<String, String> in = x.getRequestMethod().equals("POST")
                    ? parse(read(x.getRequestBody())) : parse(x.getRequestURI().getRawQuery());
            boolean post = x.getRequestMethod().equals("POST");
            if (path.equals("/api/emi")) emi(x, in);
            else if (post && path.equals("/api/accounts")) create(x, in);
            else if (post && path.equals("/api/login")) login(x, in);
            else {
                String token = x.getRequestHeaders().getFirst("X-Token");
                Account acc = sessions.get(token);
                if (acc == null) json(x, 401, "{}");
                else if (path.equals("/api/me")) me(x, acc, in);
                else if (post && path.equals("/api/logout")) {
                    sessions.remove(token);
                    json(x, 200, "{}");
                } else if (post && path.equals("/api/deposit")) money(x, acc, in, "deposit");
                else if (post && path.equals("/api/withdraw")) money(x, acc, in, "withdraw");
                else if (post && path.equals("/api/transfer")) money(x, acc, in, "transfer");
                else json(x, 404, "{}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            json(x, 500, "{}");
        } finally {
            x.close();
        }
    }

    private static void create(HttpExchange x, Map<String, String> in) throws IOException {
        String name = get(in, "name").replaceAll("\\s+", " ");
        String mobile = get(in, "mobile"), type = get(in, "type");
        String password = get(in, "password"), opening = get(in, "opening");
        boolean savings = type.equals("1");
        Map<String, String> errors = new LinkedHashMap<>();
        put(errors, "name", Accounts.nameProblem(name));
        put(errors, "mobile", Accounts.mobileProblem(mobile));
        if (!savings && !type.equals("2")) errors.put("type", "Choose Savings or Current.");
        put(errors, "password", Accounts.passwordProblem(password, name));
        if (!password.equals(get(in, "confirm"))) errors.put("confirm", "Passwords do not match.");
        put(errors, "opening", Transactions.amountProblem(opening));
        double minimum = Accounts.minimumOpening(savings);
        if (!errors.containsKey("opening") && Double.parseDouble(opening) < minimum) {
            errors.put("opening", "Opening deposit must be at least " + minimum + ".");
        }
        if (!errors.isEmpty()) {
            fail(x, errors);
            return;
        }
        Account acc = Accounts.bank.createAccount(savings, name, mobile, password, Double.parseDouble(opening));
        json(x, 200, "{\"number\":" + acc.getAccountNumber() + ",\"receipt\":" + txn(acc.getLastTransaction()) + "}");
    }

    private static void login(HttpExchange x, Map<String, String> in) throws IOException {
        String text = get(in, "number");
        if (!text.matches("\\d{1,9}")) {
            fail(x, "number", "Account number must contain digits only.");
            return;
        }
        int number = Integer.parseInt(text);
        Account acc = Accounts.bank.login(number, get(in, "password"));
        if (acc != null) {
            failures.remove(number);
            String token = UUID.randomUUID().toString();
            sessions.put(token, acc);
            json(x, 200, "{\"token\":" + q(token) + "}");
            return;
        }
        int tries = failures.merge(number, 1, Integer::sum);
        if (tries >= 3) {
            failures.remove(number);
            json(x, 429, "{\"locked\":\"Too many failed attempts. Returned to the main screen.\"}");
        } else {
            fail(x, "password", "Invalid account number or password. Attempts left: " + (3 - tries));
        }
    }

    private static void money(HttpExchange x, Account acc, Map<String, String> in, String action) throws IOException {
        String to = get(in, "to"), text = get(in, "amount");
        Map<String, String> errors = new LinkedHashMap<>();
        if (action.equals("transfer")) put(errors, "to", Transactions.receiverProblem(acc, to));
        put(errors, "amount", Transactions.amountProblem(text));
        if (!errors.isEmpty()) {
            fail(x, errors);
            return;
        }
        double amount = Double.parseDouble(text);
        boolean done;
        if (action.equals("deposit")) done = acc.deposit(amount);
        else if (action.equals("withdraw")) done = acc.withdraw(amount);
        else done = Accounts.bank.transfer(acc, Accounts.bank.find(Integer.parseInt(to)), amount);
        if (!done) {
            fail(x, "amount", "Not allowed. (" + acc.getRules() + ") Try another amount.");
            return;
        }
        json(x, 200, "{\"receipt\":" + txn(acc.getLastTransaction()) + "}");
    }

    private static void me(HttpExchange x, Account acc, Map<String, String> in) throws IOException {
        boolean full = get(in, "mode").equals("full");
        ArrayList<Transaction> list = new ArrayList<>(acc.getHistory());
        String sort = get(in, "sort");
        Reports.sortBy(list, !full ? 2 : sort.equals("2") ? 2 : sort.equals("3") ? 3 : 1);
        StringJoiner rows = new StringJoiner(",", "[", "]");
        for (Transaction t : list.subList(0, full ? list.size() : Math.min(5, list.size()))) rows.add(txn(t));
        json(x, 200, "{\"number\":" + acc.getAccountNumber() + ",\"name\":" + q(acc.getHolderName())
                + ",\"type\":" + q(acc.getAccountType()) + ",\"rules\":" + q(acc.getRules())
                + ",\"balance\":" + acc.getBalance() + ",\"history\":" + rows + "}");
    }

    private static void emi(HttpExchange x, Map<String, String> in) throws IOException {
        if (!API_KEY.equals(x.getRequestHeaders().getFirst("X-API-Key"))) {
            json(x, 403, "{\"errors\":{\"emi\":\"Invalid API key.\"}}");
            return;
        }
        try {
            double loan = Double.parseDouble(get(in, "loan")), rate = Double.parseDouble(get(in, "rate"));
            int years = Integer.parseInt(get(in, "years"));
            String problem = Emi.problem(loan, rate, years);
            if (problem != null) fail(x, "emi", problem);
            else json(x, 200, Emi.json(loan, rate, years, get(in, "view").equals("yearly")));
        } catch (NumberFormatException e) {
            fail(x, "emi", "Enter valid numbers.");
        }
    }

    // helpers
    private static String txn(Transaction t) {
        return "{\"id\":" + q(t.getId()) + ",\"time\":" + q(t.getTime()) + ",\"type\":" + q(t.getType())
                + ",\"amount\":" + t.getAmount() + ",\"balance\":" + t.getBalanceAfter() + ",\"note\":" + q(t.getNote()) + "}";
    }

    private static String q(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < ' ') b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }

    private static String get(Map<String, String> m, String key) {
        return m.getOrDefault(key, "").trim();
    }

    private static void put(Map<String, String> errors, String key, String problem) {
        if (problem != null) errors.put(key, problem);
    }

    private static void fail(HttpExchange x, String key, String message) throws IOException {
        fail(x, Collections.singletonMap(key, message));
    }

    private static void fail(HttpExchange x, Map<String, String> errors) throws IOException {
        StringJoiner j = new StringJoiner(",", "{\"errors\":{", "}}");
        errors.forEach((k, v) -> j.add(q(k) + ":" + q(v)));
        json(x, 400, j.toString());
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        for (int n; (n = in.read(buf)) > 0; ) {
            out.write(buf, 0, n);
            if (out.size() > 10000) throw new IOException("Request too large");
        }
        return out.toString("UTF-8");
    }

    private static Map<String, String> parse(String s) throws IOException {
        Map<String, String> m = new HashMap<>();
        if (s == null || s.isEmpty()) return m;
        for (String pair : s.split("&")) {
            String[] p = pair.split("=", 2);
            m.put(URLDecoder.decode(p[0], "UTF-8"), p.length > 1 ? URLDecoder.decode(p[1], "UTF-8") : "");
        }
        return m;
    }

    private static void json(HttpExchange x, int status, String body) throws IOException {
        send(x, status, "application/json", body.getBytes("UTF-8"));
    }

    private static void send(HttpExchange x, int status, String type, byte[] body) throws IOException {
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(status, body.length);
        x.getResponseBody().write(body);
    }
}
