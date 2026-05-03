package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MapServer {
    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://127.0.0.1:3306/car_data"
                    + "?useSSL=false"
                    + "&serverTimezone=Asia/Shanghai"
                    + "&allowPublicKeyRetrieval=true"
                    + "&createDatabaseIfNotExist=true"
                    + "&useUnicode=true"
                    + "&characterEncoding=utf8";

    // TODO: 复现时请修改为你的数据库用户名和密码，或设置环境变量 TRAFFIC_DB_USER 和 TRAFFIC_DB_PASSWORD
    private static final String DB_URL = config("traffic.db.url", "TRAFFIC_DB_URL", DEFAULT_DB_URL);
    private static final String USER = config("traffic.db.user", "TRAFFIC_DB_USER", "YOUR_DB_USER");
    private static final String PASS = config("traffic.db.password", "TRAFFIC_DB_PASSWORD", "YOUR_DB_PASSWORD");
    private static final int PORT = Integer.parseInt(config("traffic.map.port", "TRAFFIC_MAP_PORT", "8085"));

    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", PORT), 0);
        server.createContext("/", new StaticMapHandler());
        server.createContext("/map.html", new StaticMapHandler());
        server.createContext("/health", new HealthHandler());
        server.createContext("/getPoints", new PointsHandler());
        server.createContext("/getCarPoints", new CarPointsHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("Map data server started at http://localhost:" + PORT + "/");
    }

    static class StaticMapHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!Objects.equals(exchange.getRequestMethod(), "GET")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            Path mapPath = Path.of("src", "main", "java", "map.html");
            if (!Files.exists(mapPath)) {
                send(exchange, 404, "{\"error\":\"map.html not found\"}");
                return;
            }

            byte[] bytes = Files.readAllBytes(mapPath);
            exchange.getResponseHeaders().set("Content-Type", "text/html;charset=utf-8");
            exchange.getResponseHeaders().set("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
            exchange.getResponseHeaders().set("Pragma", "no-cache");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    static class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            send(exchange, 200, "{\"status\":\"ok\"}");
        }
    }

    static class PointsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            withCors(exchange);
            if (Objects.equals(exchange.getRequestMethod(), "OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                send(exchange, 200, queryLatestCarPointsAsJson());
            } catch (Exception e) {
                e.printStackTrace();
                send(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    static class CarPointsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            withCors(exchange);
            if (Objects.equals(exchange.getRequestMethod(), "OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
            String carId = params.getOrDefault("carId", "");
            int limit = parseLimit(params.get("limit"), 500);

            try {
                if (carId.isBlank() || "all".equalsIgnoreCase(carId)) {
                    send(exchange, 200, queryLatestCarPointsAsJson());
                } else {
                    send(exchange, 200, queryCarPointsByIdAsJson(carId, limit));
                }
            } catch (Exception e) {
                e.printStackTrace();
                send(exchange, 500, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    private static String queryLatestCarPointsAsJson() throws SQLException {
        String sql = """
                SELECT c.car_id, c.longitude AS lng, c.latitude AS lat, c.speed, c.type, c.timestamp
                FROM car c
                INNER JOIN (
                    SELECT car_id, MAX(id) AS latest_id
                    FROM car
                    GROUP BY car_id
                ) latest ON latest.latest_id = c.id
                ORDER BY c.car_id
                """;

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return resultSetToJson(rs);
        }
    }

    private static String queryCarPointsByIdAsJson(String carId, int limit) throws SQLException {
        String sql = """
                SELECT car_id, longitude AS lng, latitude AS lat, speed, type, timestamp
                FROM car
                WHERE car_id = ?
                ORDER BY id DESC
                LIMIT ?
                """;

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, carId);
            pstmt.setInt(2, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                return resultSetToJson(rs, true);
            }
        }
    }

    private static String resultSetToJson(ResultSet rs) throws SQLException {
        return resultSetToJson(rs, false);
    }

    private static String resultSetToJson(ResultSet rs, boolean reverse) throws SQLException {
        StringBuilder rows = new StringBuilder(1024);
        rows.append("[");
        boolean first = true;
        while (rs.next()) {
            if (!first) {
                rows.append(',');
            }
            first = false;
            appendPoint(rows, rs);
        }
        rows.append("]");

        if (!reverse) {
            return rows.toString();
        }
        return reverseJsonArray(rows.toString());
    }

    private static void appendPoint(StringBuilder sb, ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("timestamp");
        sb.append('{')
                .append("\"carId\":\"").append(escapeJson(rs.getString("car_id"))).append("\",")
                .append("\"lng\":").append(rs.getDouble("lng")).append(',')
                .append("\"lat\":").append(rs.getDouble("lat")).append(',')
                .append("\"speed\":").append(rs.getDouble("speed")).append(',')
                .append("\"type\":\"").append(escapeJson(rs.getString("type"))).append("\",")
                .append("\"timestamp\":\"").append(timestamp == null ? "" : timestamp).append("\"")
                .append('}');
    }

    private static String reverseJsonArray(String json) {
        if ("[]".equals(json)) {
            return json;
        }
        String content = json.substring(1, json.length() - 1);
        String[] items = content.split("(?<=\\}),");
        StringBuilder reversed = new StringBuilder(json.length()).append("[");
        for (int i = items.length - 1; i >= 0; i--) {
            if (i < items.length - 1) {
                reversed.append(',');
            }
            reversed.append(items[i]);
        }
        return reversed.append("]").toString();
    }

    private static void withCors(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void send(HttpExchange exchange, int code, String body) throws IOException {
        withCors(exchange);
        exchange.getResponseHeaders().set("Content-Type", "application/json;charset=utf-8");
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> result = new HashMap<>();
        if (query == null || query.isBlank()) {
            return result;
        }
        for (String part : query.split("&")) {
            String[] kv = part.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            result.put(key, value);
        }
        return result;
    }

    private static int parseLimit(String value, int defaultLimit) {
        try {
            int parsed = Integer.parseInt(value);
            return Math.max(1, Math.min(parsed, 2000));
        } catch (Exception ignored) {
            return defaultLimit;
        }
    }

    private static String config(String propertyName, String envName, String defaultValue) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return defaultValue;
    }

    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}