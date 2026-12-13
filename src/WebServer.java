
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.*;

public class WebServer {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/", WebServer::handleApi);
        server.createContext("/", WebServer::serveWebsite);

        server.setExecutor(null);
        server.start();

        System.out.println("Emergency SOS Website running at http://localhost:8080");
    }

    private static void handleApi(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (!method.equals("GET") && !method.equals("POST")) {
                send(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed\"}");
                return;
            }

            Map<String, String> data;

            if (method.equals("POST")) {
                String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
                );
                data = parseForm(body);
            } else {
                data = parseForm(exchange.getRequestURI().getRawQuery());
            }

            if (path.equals("/api/register") && method.equals("POST")) {
                register(exchange, data);
            } else if (path.equals("/api/login") && method.equals("POST")) {
                login(exchange, data);
            } else if (path.equals("/api/contacts") && method.equals("GET")) {
                getContacts(exchange, data);
            } else if (path.equals("/api/contacts/add") && method.equals("POST")) {
                addContact(exchange, data);
            } else if (path.equals("/api/contacts/delete") && method.equals("POST")) {
                deleteContact(exchange, data);
            } else if (path.equals("/api/sos") && method.equals("POST")) {
                generateSOS(exchange, data);
            } else if (path.equals("/api/history") && method.equals("GET")) {
                getHistory(exchange, data);
            } else if (path.equals("/api/analytics") && method.equals("GET")) {
                getAnalytics(exchange, data);
            } else {
                send(exchange, 404, "{\"success\":false,\"message\":\"API not found\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            send(exchange, 500, "{\"success\":false,\"message\":\"Server error\"}");
        }
    }

    private static Map<String, String> parseForm(String body) throws Exception {
        Map<String, String> values = new HashMap<>();

        if (body == null || body.isEmpty()) {
            return values;
        }

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(parts[0], "UTF-8");
            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], "UTF-8")
                : "";

            values.put(key, value);
        }

        return values;
    }

    private static String hashPassword(String password) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

        StringBuilder result = new StringBuilder();

        for (byte b : hash) {
            result.append(String.format("%02x", b));
        }

        return result.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");
    }

    private static int getUserId(Map<String, String> data) {
        return Integer.parseInt(data.getOrDefault("userId", "0"));
    }

    private static void register(HttpExchange ex, Map<String, String> data)
            throws Exception {

        String name = data.getOrDefault("name", "").trim();
        String email = data.getOrDefault("email", "").trim();
        String password = data.getOrDefault("password", "");

        if (name.isEmpty() || email.isEmpty() || password.length() < 6) {
            send(ex, 400, "{\"success\":false,\"message\":\"Enter valid details. Password must have at least 6 characters.\"}");
            return;
        }

        String sql = "INSERT INTO users (full_name,email,password_hash) VALUES (?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashPassword(password));

            ps.executeUpdate();

            send(ex, 200, "{\"success\":true,\"message\":\"Registration successful! Please login.\"}");

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                send(ex, 409, "{\"success\":false,\"message\":\"Email already registered.\"}");
            } else {
                throw e;
            }
        }
    }

    private static void login(HttpExchange ex, Map<String, String> data)
            throws Exception {

        String sql = "SELECT user_id,full_name FROM users WHERE email=? AND password_hash=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, data.getOrDefault("email", ""));
            ps.setString(2, hashPassword(data.getOrDefault("password", "")));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String response = "{\"success\":true,\"userId\":" +
                        rs.getInt("user_id") +
                        ",\"name\":\"" + escape(rs.getString("full_name")) + "\"}";

                    send(ex, 200, response);
                } else {
                    send(ex, 401, "{\"success\":false,\"message\":\"Invalid email or password.\"}");
                }
            }
        }
    }

    private static void getContacts(HttpExchange ex, Map<String, String> data)
            throws Exception {

        int userId = getUserId(data);

        String sql = "SELECT contact_id,contact_name,phone_number,relationship " +
                     "FROM emergency_contacts WHERE user_id=? ORDER BY contact_id DESC";

        StringBuilder json = new StringBuilder(
            "{\"success\":true,\"contacts\":["
        );

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;

                while (rs.next()) {
                    if (!first) {
                        json.append(",");
                    }

                    first = false;

                    json.append("{\"id\":").append(rs.getInt("contact_id"))
                        .append(",\"name\":\"").append(escape(rs.getString("contact_name")))
                        .append("\",\"phone\":\"").append(escape(rs.getString("phone_number")))
                        .append("\",\"relationship\":\"").append(escape(rs.getString("relationship")))
                        .append("\"}");
                }
            }
        }

        json.append("]}");
        send(ex, 200, json.toString());
    }

    private static void addContact(HttpExchange ex, Map<String, String> data)
            throws Exception {

        int userId = getUserId(data);
        String name = data.getOrDefault("name", "").trim();
        String phone = data.getOrDefault("phone", "").trim();
        String relation = data.getOrDefault("relationship", "").trim();

        if (userId <= 0 || name.isEmpty() || !phone.matches("[0-9]{10,15}")) {
            send(ex, 400, "{\"success\":false,\"message\":\"Enter a name and a valid 10-15 digit phone number.\"}");
            return;
        }

        String sql = "INSERT INTO emergency_contacts " +
                     "(user_id,contact_name,phone_number,relationship) VALUES (?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setString(3, phone);
            ps.setString(4, relation);
            ps.executeUpdate();

            send(ex, 200, "{\"success\":true,\"message\":\"Contact added.\"}");
        }
    }

    private static void deleteContact(HttpExchange ex, Map<String, String> data)
            throws Exception {

        String sql = "DELETE FROM emergency_contacts WHERE contact_id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(data.get("contactId")));
            ps.setInt(2, getUserId(data));

            ps.executeUpdate();

            send(ex, 200, "{\"success\":true,\"message\":\"Contact deleted.\"}");
        }
    }

    private static void generateSOS(HttpExchange ex, Map<String, String> data)
            throws Exception {

        int userId = getUserId(data);
        String location = data.getOrDefault("location", "").trim();

        if (userId <= 0 || location.isEmpty()) {
            send(ex, 400, "{\"success\":false,\"message\":\"User and location are required.\"}");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String check = "SELECT COUNT(*) FROM emergency_contacts WHERE user_id=?";

            try (PreparedStatement ps = con.prepareStatement(check)) {
                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();

                    if (rs.getInt(1) == 0) {
                        send(ex, 400, "{\"success\":false,\"message\":\"Add an emergency contact first.\"}");
                        return;
                    }
                }
            }
        }

        AlertExecutor executor = new AlertExecutor();
        AlertRecord savedAlert = executor.executeSOS(userId, location);

        String response = "{\"success\":true,\"message\":\"SOS alert saved successfully in the database.\",\"alertId\":" +
                savedAlert.getAlertId() + "}";

        send(ex, 200, response);
    }

    private static void getAnalytics(HttpExchange ex, Map<String, String> data)
            throws Exception {

        int userId = getUserId(data);

        if (userId <= 0) {
            send(ex, 400, "{\"success\":false,\"message\":\"Valid user ID is required.\"}");
            return;
        }

        AlertAnalyticsService service = new AlertAnalyticsService();

        long total = service.getTotalAlerts(userId);
        long pending = service.getPendingAlerts(userId);
        long resolved = service.getResolvedAlerts(userId);

        Set<String> locations = service.getUniqueLocations(userId);
        Map<String, Long> statusSummary = service.getStatusSummary(userId);

        StringBuilder json = new StringBuilder();

        json.append("{\"success\":true");
        json.append(",\"totalAlerts\":").append(total);
        json.append(",\"pendingAlerts\":").append(pending);
        json.append(",\"resolvedAlerts\":").append(resolved);

        json.append(",\"uniqueLocations\":[");

        boolean first = true;

        for (String location : locations) {
            if (!first) {
                json.append(",");
            }

            first = false;
            json.append("\"").append(escape(location)).append("\"");
        }

        json.append("],\"statusSummary\":{");

        first = true;

        for (Map.Entry<String, Long> entry : statusSummary.entrySet()) {
            if (!first) {
                json.append(",");
            }

            first = false;

            json.append("\"")
                .append(escape(entry.getKey()))
                .append("\":")
                .append(entry.getValue());
        }

        json.append("}}");

        send(ex, 200, json.toString());
    }

    private static void getHistory(HttpExchange ex, Map<String, String> data)
            throws Exception {

        int userId = getUserId(data);

        String sql = "SELECT alert_id,location,alert_status,alert_time " +
                     "FROM sos_alerts WHERE user_id=? ORDER BY alert_time DESC";

        StringBuilder json = new StringBuilder(
            "{\"success\":true,\"alerts\":["
        );

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;

                while (rs.next()) {
                    if (!first) {
                        json.append(",");
                    }

                    first = false;

                    json.append("{\"id\":").append(rs.getInt("alert_id"))
                        .append(",\"location\":\"").append(escape(rs.getString("location")))
                        .append("\",\"status\":\"").append(escape(rs.getString("alert_status")))
                        .append("\",\"time\":\"").append(escape(rs.getString("alert_time")))
                        .append("\"}");
                }
            }
        }

        json.append("]}");
        send(ex, 200, json.toString());
    }

    private static void serveWebsite(HttpExchange ex) throws IOException {

        String path = ex.getRequestURI().getPath();

        if (path.equals("/")) {
            path = "/index.html";
        }

        if (!path.matches("/(index\\.html|style\\.css|script\\.js)")) {
            send(ex, 404, "Not found");
            return;
        }

        File file = new File("web", path.substring(1));

        if (!file.isFile()) {
            send(ex, 404, "File not found");
            return;
        }

        String type = "text/plain; charset=UTF-8";

        if (path.endsWith(".html")) {
            type = "text/html; charset=UTF-8";
        }

        if (path.endsWith(".css")) {
            type = "text/css; charset=UTF-8";
        }

        if (path.endsWith(".js")) {
            type = "application/javascript; charset=UTF-8";
        }

        ex.getResponseHeaders().set("Content-Type", type);

        byte[] content = java.nio.file.Files.readAllBytes(file.toPath());

        ex.sendResponseHeaders(200, content.length);

        try (OutputStream out = ex.getResponseBody()) {
            out.write(content);
        }
    }

    private static void send(HttpExchange ex, int status, String response)
            throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        ex.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        ex.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
