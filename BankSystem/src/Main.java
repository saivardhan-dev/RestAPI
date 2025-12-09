import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

// ---------------------- MAIN ----------------------
public class Main {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/createAccount", new CreateAccountHandler());
        server.createContext("/deposit", new DepositHandler());
        server.createContext("/withdraw", new WithdrawHandler());
        server.createContext("/balance", new BalanceHandler());
        server.createContext("/accounts", new ListAccountsHandler());

        server.setExecutor(null); // default executor
        server.start();

        System.out.println("Bank API running at: http://localhost:8080/");
    }
}

// ---------------------- BANK STORAGE ----------------------
class BankStore {
    static Map<Integer, Account> accounts = new HashMap<>();
    static int nextId = 1;

    public static synchronized Account createAccount(String name, double initialBalance) {
        int id = nextId++;
        Account acc = new Account(id, name, initialBalance);
        accounts.put(id, acc);
        return acc;
    }

    public static Account getAccount(int id) {
        return accounts.get(id);
    }
}

// ---------------------- MODEL ----------------------
class Account {
    int id;
    String ownerName;
    double balance;

    Account(int id, String ownerName, double balance) {
        this.id = id;
        this.ownerName = ownerName;
        this.balance = balance;
    }

    void deposit(double amount) {
        balance += amount;
    }

    boolean withdraw(double amount) {
        if (amount <= 0) return false;
        if (balance < amount) return false;
        balance -= amount;
        return true;
    }

    @Override
    public String toString() {
        return "Account{id=" + id + ", owner='" + ownerName + "', balance=" + balance + "}";
    }
}

// ---------------------- UTIL: QUERY PARSER ----------------------
class QueryUtils {
    public static Map<String, String> queryToMap(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null) return result;

        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            String key = kv[0];
            String value = kv.length > 1 ? kv[1] : "";
            result.put(key, value);
        }
        return result;
    }

    public static void writeResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}

// ---------------------- HANDLERS ----------------------

// POST/GET /createAccount?name=Vardhan&initial=1000
class CreateAccountHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Map<String, String> params = QueryUtils.queryToMap(exchange.getRequestURI().getQuery());

        String name = params.get("name");
        String initialStr = params.getOrDefault("initial", "0");

        if (name == null || name.isEmpty()) {
            QueryUtils.writeResponse(exchange, 400, "Missing 'name' parameter");
            return;
        }

        double initial;
        try {
            initial = Double.parseDouble(initialStr);
        } catch (NumberFormatException e) {
            QueryUtils.writeResponse(exchange, 400, "Invalid 'initial' amount");
            return;
        }

        Account acc = BankStore.createAccount(name, initial);
        String response = "Account created: " + acc.toString();

        QueryUtils.writeResponse(exchange, 200, response);
    }
}

// /deposit?id=1&amount=500
class DepositHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Map<String, String> params = QueryUtils.queryToMap(exchange.getRequestURI().getQuery());

        String idStr = params.get("id");
        String amtStr = params.get("amount");

        if (idStr == null || amtStr == null) {
            QueryUtils.writeResponse(exchange, 400, "Missing 'id' or 'amount'");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            double amount = Double.parseDouble(amtStr);

            Account acc = BankStore.getAccount(id);
            if (acc == null) {
                QueryUtils.writeResponse(exchange, 404, "Account not found");
                return;
            }

            if (amount <= 0) {
                QueryUtils.writeResponse(exchange, 400, "Amount must be positive");
                return;
            }

            acc.deposit(amount);
            QueryUtils.writeResponse(exchange, 200, "Deposited " + amount + ", New Balance = " + acc.balance);

        } catch (NumberFormatException e) {
            QueryUtils.writeResponse(exchange, 400, "Invalid 'id' or 'amount' format");
        }
    }
}

// /withdraw?id=1&amount=200
class WithdrawHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Map<String, String> params = QueryUtils.queryToMap(exchange.getRequestURI().getQuery());

        String idStr = params.get("id");
        String amtStr = params.get("amount");

        if (idStr == null || amtStr == null) {
            QueryUtils.writeResponse(exchange, 400, "Missing 'id' or 'amount'");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            double amount = Double.parseDouble(amtStr);

            Account acc = BankStore.getAccount(id);
            if (acc == null) {
                QueryUtils.writeResponse(exchange, 404, "Account not found");
                return;
            }

            boolean ok = acc.withdraw(amount);
            if (!ok) {
                QueryUtils.writeResponse(exchange, 400, "Insufficient balance or invalid amount");
                return;
            }

            QueryUtils.writeResponse(exchange, 200, "Withdrawn " + amount + ", New Balance = " + acc.balance);

        } catch (NumberFormatException e) {
            QueryUtils.writeResponse(exchange, 400, "Invalid 'id' or 'amount' format");
        }
    }
}

// /balance?id=1
class BalanceHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Map<String, String> params = QueryUtils.queryToMap(exchange.getRequestURI().getQuery());

        String idStr = params.get("id");
        if (idStr == null) {
            QueryUtils.writeResponse(exchange, 400, "Missing 'id'");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Account acc = BankStore.getAccount(id);
            if (acc == null) {
                QueryUtils.writeResponse(exchange, 404, "Account not found");
                return;
            }

            String response = "Account " + acc.id + " (" + acc.ownerName + ") Balance = " + acc.balance;
            QueryUtils.writeResponse(exchange, 200, response);

        } catch (NumberFormatException e) {
            QueryUtils.writeResponse(exchange, 400, "Invalid 'id' format");
        }
    }
}

// /accounts
class ListAccountsHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (BankStore.accounts.isEmpty()) {
            QueryUtils.writeResponse(exchange, 200, "No accounts found");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("All Accounts:\n");
        for (Account acc : BankStore.accounts.values()) {
            sb.append(acc.toString()).append("\n");
        }

        QueryUtils.writeResponse(exchange, 200, sb.toString());
    }
}