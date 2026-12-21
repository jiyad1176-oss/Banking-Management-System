import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

// A tiny web server built into Java (no extra libraries needed).
//  1. It serves the website files from the "web" folder.
//  2. It answers /api/... requests by calling our existing Bank class.
public class WebServer {

    static Bank bank = new Bank();
    static final Path WEB_DIR = Paths.get("web").toAbsolutePath().normalize();
    static final int PORT = 9090;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api", WebServer::handleApi);   // data requests
        server.createContext("/", WebServer::handleStatic);   // html, css, js files
        server.start();
        System.out.println("Banking website running at http://localhost:" + PORT);
        System.out.println("Press Ctrl + C to stop.");
    }

    // ================= API (talks to MySQL through Bank) =================
    static void handleApi(HttpExchange ex) throws IOException {
        Map<String, String> p = new HashMap<>();
        parseInto(p, ex.getRequestURI().getRawQuery());                 // ?acc=1001
        if ("POST".equals(ex.getRequestMethod())) {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            parseInto(p, body);                                         // form fields
        }

        String json;
        try {
            json = route(ex.getRequestURI().getPath(), p);
        } catch (InsufficientFundsException e) {
            json = error(e.getMessage());
        } catch (IllegalArgumentException e) {
            json = error(e.getMessage());
        } catch (SQLException e) {
            json = error("Database error: " + e.getMessage());
        }
        send(ex, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    static String route(String path, Map<String, String> p)
            throws SQLException, InsufficientFundsException {
        switch (path) {
            // ----- lists (return a JSON array) -----
            case "/api/customers":
                return rows("SELECT * FROM customers ORDER BY customer_id");
            case "/api/accounts":
                return rows("SELECT a.account_no, c.name AS customer, b.branch_name AS branch, "
                          + "a.account_type, a.balance FROM accounts a "
                          + "JOIN customers c ON a.customer_id = c.customer_id "
                          + "JOIN branches b ON a.branch_id = b.branch_id ORDER BY a.account_no");
            case "/api/branches":
                return rows("SELECT * FROM branches ORDER BY branch_id");
            case "/api/employees":
                return rows("SELECT e.emp_id, e.name, e.role, b.branch_name "
                          + "FROM employees e JOIN branches b ON e.branch_id = b.branch_id "
                          + "ORDER BY e.emp_id");
            case "/api/account-types":
                return rows("SELECT * FROM account_types");
            case "/api/transactions":
                return rows("SELECT txn_id, txn_type, amount, txn_date FROM transactions "
                          + "WHERE account_no = ? ORDER BY txn_id DESC", intParam(p, "acc"));

            // ----- actions (return a JSON object) -----
            case "/api/customer": {
                String name = need(p, "name");
                int id = bank.createCustomer(new Customer(name, p.getOrDefault("phone", ""),
                                                          p.getOrDefault("email", "")));
                return ok("Customer created. Customer ID: " + id);
            }
            case "/api/account": {
                String type = need(p, "type").toUpperCase();
                if (!type.equals("SAVINGS") && !type.equals("CURRENT")) {
                    throw new IllegalArgumentException("Account type must be SAVINGS or CURRENT.");
                }
                int accNo = bank.createAccount(intParam(p, "customerId"), intParam(p, "branchId"),
                                               type, dblParam(p, "opening"));
                return ok(type + " account created. Account number: " + accNo);
            }
            case "/api/deposit":
                bank.deposit(intParam(p, "acc"), dblParam(p, "amount"));
                return ok("Deposit successful.");
            case "/api/withdraw":
                bank.withdraw(intParam(p, "acc"), dblParam(p, "amount"));
                return ok("Withdrawal successful.");
            case "/api/transfer":
                bank.transfer(intParam(p, "from"), intParam(p, "to"), dblParam(p, "amount"));
                return ok("Transfer successful.");
            case "/api/balance":
                return "{\"ok\":true,\"balance\":" + bank.getBalance(intParam(p, "acc")) + "}";
            case "/api/interest":
                return "{\"ok\":true,\"interest\":"
                     + bank.calculateInterest(intParam(p, "acc"), intParam(p, "years")) + "}";
            default:
                return error("Unknown API: " + path);
        }
    }

    // ================= Static files (the website) =================
    static void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        try {
            Path file = WEB_DIR.resolve(path.substring(1)).normalize();
            // block attempts like /../../secret.txt
            if (file.startsWith(WEB_DIR) && Files.isRegularFile(file)) {
                send(ex, 200, contentType(file.toString()), Files.readAllBytes(file));
                return;
            }
        } catch (InvalidPathException e) {
            // fall through to 404
        }
        send(ex, 404, "text/plain; charset=utf-8", "404 Not found".getBytes(StandardCharsets.UTF_8));
    }

    static String contentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css"))  return "text/css; charset=utf-8";
        if (name.endsWith(".js"))   return "application/javascript; charset=utf-8";
        if (name.endsWith(".svg"))  return "image/svg+xml";
        if (name.endsWith(".png"))  return "image/png";
        return "application/octet-stream";
    }

    // ================= Small helpers =================
    static void send(HttpExchange ex, int code, String type, byte[] data) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }

    static void parseInto(Map<String, String> map, String text) {
        if (text == null || text.isEmpty()) return;
        for (String pair : text.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
    }

    static String need(Map<String, String> p, String key) {
        String v = p.get(key);
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException(key + " is required.");
        }
        return v.trim();
    }

    static int intParam(Map<String, String> p, String key) {
        try {
            return Integer.parseInt(need(p, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(key + " must be a whole number.");
        }
    }

    static double dblParam(Map<String, String> p, String key) {
        try {
            return Double.parseDouble(need(p, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(key + " must be a number.");
        }
    }

    static String ok(String message) {
        return "{\"ok\":true,\"message\":\"" + esc(message) + "\"}";
    }

    static String error(String message) {
        return "{\"ok\":false,\"error\":\"" + esc(message) + "\"}";
    }

    static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", " ").replace("\r", " ").replace("\t", " ");
    }

    // Runs any SELECT and turns the result into a JSON array of objects.
    static String rows(String sql, Object... params) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            StringBuilder sb = new StringBuilder("[");
            boolean firstRow = true;
            while (rs.next()) {
                if (!firstRow) sb.append(",");
                firstRow = false;
                sb.append("{");
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    if (i > 1) sb.append(",");
                    Object v = rs.getObject(i);
                    sb.append("\"").append(md.getColumnLabel(i)).append("\":");
                    if (v == null)                sb.append("null");
                    else if (v instanceof Number) sb.append(v);
                    else                          sb.append("\"").append(esc(v.toString())).append("\"");
                }
                sb.append("}");
            }
            return sb.append("]").toString();
        }
    }
}